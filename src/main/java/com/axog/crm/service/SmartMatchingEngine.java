package com.axog.crm.service;

import com.axog.crm.dto.response.MatchedContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SmartMatchingEngine {

    private static final int MAX_RESULTS = 50;

    @Autowired
    private ContractorRepository contractorRepo;
    @Autowired
    private LeadRepository leadRepo;

    @Transactional(readOnly = true)
    public List<MatchedContractorResponse> getMatchedContractors(Long leadId, String status) {
        Lead lead = leadRepo.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", leadId));

        return matchByPincodeAndDistrict(
                lead.getPincode(),
                lead.getDistrict(),
                lead.getConstructionWork(),
                lead.getLatitude() != null ? lead.getLatitude().doubleValue() : null,
                lead.getLongitude() != null ? lead.getLongitude().doubleValue() : null,
                status);
    }

    /**
     * RANKING ENGINE
     * Priority (Points Based):
     * 1. Match Work Category (+20000 pts)
     * 2. Match Exact Pincode (+10000 pts)
     * 3. Grade (Grade * 1000 pts)
     * 4. Package Amount (PackageAmount / 10 pts)
     * 5. Distance Penalty (-10 pts per km)
     */
    @Transactional(readOnly = true)
    public List<MatchedContractorResponse> matchByPincodeAndDistrict(
            String pincode, String district, String workCategory,
            Double leadLat, Double leadLng, String status) {

        List<ScoredContractor> scored = matchAndScore(pincode, district, workCategory, leadLat, leadLng, status, MAX_RESULTS);

        final String leadDistrict = district;
        return scored.stream()
                .map(s -> {
                    MatchedContractorResponse r = toResponse(s.contractor, s.distanceKm, s.totalScore);
                    // If contractor matched via serviceDistricts (their primary district is different
                    // from the lead's district), hide the distance — showing distance from their home
                    // district to the lead would be misleading since they've explicitly opted into
                    // serving this district.
                    if (leadDistrict != null && !leadDistrict.isEmpty()
                            && s.contractor.getDistrict() != null
                            && !s.contractor.getDistrict().equalsIgnoreCase(leadDistrict)
                            && isServiceDistrictMatch(s.contractor.getServiceDistricts(), leadDistrict)) {
                        r.setDistanceKm(null);
                    }
                    return r;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ScoredContractor> matchAndScore(
            String pincode, String district, String workCategory,
            Double leadLat, Double leadLng, String status, int limit) {

        // Step 1 — Fetch contractors who match the lead's district or serviceDistricts
        List<Contractor> candidates;
        if (status != null && !status.isEmpty()) {
            com.axog.crm.enums.ContractorStatus enumStatus;
            try {
                enumStatus = com.axog.crm.enums.ContractorStatus.valueOf(status.toUpperCase());
                candidates = new java.util.ArrayList<>(contractorRepo.findMatchingContractorsByStatus(
                        district != null ? district : "",
                        enumStatus,
                        org.springframework.data.domain.Pageable.unpaged()
                ));
            } catch (Exception e) {
                candidates = new java.util.ArrayList<>(contractorRepo.findActiveMatchingContractors(
                        district != null ? district : "",
                        org.springframework.data.domain.Pageable.unpaged()
                ));
            }
        } else {
            candidates = new java.util.ArrayList<>(contractorRepo.findActiveMatchingContractors(
                    district != null ? district : "",
                    org.springframework.data.domain.Pageable.unpaged()
            ));
        }

        // Step 2 — Score and sort each contractor using points
        List<ScoredContractor> scored = candidates.stream()
                .map(c -> calculateScore(c, leadLat, leadLng, pincode, workCategory))
                // Primary sort: package tier (Diamond always before Platinum, etc.)
                // Secondary sort: within same tier, sort by detail score (proximity, work, grade)
                .sorted(Comparator
                        .comparingInt(ScoredContractor::getTierRank).reversed()
                        .thenComparingDouble(ScoredContractor::getTotalScore).reversed())
                .collect(Collectors.toList());

        // Step 3 — Limit results
        return scored.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** Returns true if the comma-separated serviceDistricts string contains the given district. */
    private boolean isServiceDistrictMatch(String serviceDistricts, String district) {
        if (serviceDistricts == null || serviceDistricts.trim().isEmpty()) return false;
        for (String sd : serviceDistricts.split(",")) {
            if (sd.trim().equalsIgnoreCase(district.trim())) return true;
        }
        return false;
    }

    private ScoredContractor calculateScore(Contractor c, Double leadLat, Double leadLng, String leadPincode, String leadWork) {
        Double distKm = null;
        if (leadLat != null && leadLng != null && c.getLatitude() != null && c.getLongitude() != null) {
            distKm = haversineKm(leadLat, leadLng, c.getLatitude().doubleValue(), c.getLongitude().doubleValue());
        }

        double totalScore = 0;

        // 1. Work Category Match Boost (30% Weight = 30,000 pts)
        if (leadWork != null && !leadWork.isEmpty() && c.getWorkCategories() != null) {
            if (c.getWorkCategories().toLowerCase().contains(leadWork.toLowerCase())) {
                totalScore += 30000.0;
            }
        }

        // 2. Active Contractor Boost (25% Weight = 25,000 pts)
        if (c.getStatus() == com.axog.crm.enums.ContractorStatus.ACTIVE) {
            totalScore += 25000.0;
        }

        // 3. Proximity / Km Score (20% Weight = max 20,000 pts)
        double scoreKm = 0.0;
        if (distKm != null) {
            // Deduct points based on distance up to 150km
            scoreKm = 20000.0 * (1.0 - (distKm / 150.0));
            if (scoreKm < 0.0) scoreKm = 0.0;
        }

        // 4. Package Plan / Amount Score (15% Weight = max 15,000 pts)
        double scorePackage = 0.0;
        // Prefer currentPackage.planType (authoritative) over the packagePlan column (can be stale)
        PackagePlan plan = (c.getCurrentPackage() != null && c.getCurrentPackage().getPlanType() != null)
                ? c.getCurrentPackage().getPlanType()
                : (c.getPackagePlan() != null ? c.getPackagePlan() : PackagePlan.COPPER);
        int amt = c.getPackageAmount() != null ? c.getPackageAmount() : 0;

        if (plan == PackagePlan.DIAMOND) {
            scorePackage = 15000.0;
        } else if (plan == PackagePlan.PLATINUM) {
            scorePackage = 12500.0;
        } else if (plan == PackagePlan.GOLDEN) {
            scorePackage = 10000.0;
        } else if (plan == PackagePlan.SILVER) {
            scorePackage = 7500.0;
        } else if (plan == PackagePlan.COPPER) {
            scorePackage = 5000.0;
        } else if (plan == PackagePlan.FREE_5YEAR) {
            scorePackage = 2500.0;
        }
        
        scorePackage += (amt / 10.0); // Adds a minor bump based on the exact amount paid

        // 5. Grade Score (10% Weight = max 10,000 pts)
        double scoreGrade = 10000.0 * ((c.getGrade() != null ? c.getGrade() : 1) / 5.0);

        // 6. Lazy Profile Penalty (-10% Weight = -10,000 pts)
        double penaltyLazy = 0.0;
        if (c.getStatus() == com.axog.crm.enums.ContractorStatus.LAZY_PROFILE) {
            penaltyLazy = -10000.0;
        }

        totalScore += scoreKm + scoreGrade + scorePackage + penaltyLazy;

        // Tier rank: used as the primary sort key so Diamond always appears above Platinum, etc.
        int tierRank = planTierRank(plan);

        return new ScoredContractor(c, distKm, totalScore, tierRank);
    }

    public static double haversineKm(double lat1, double lng1, double lat2, double lng2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(R * c * 10.0) / 10.0;
    }

    private static int planWeight(PackagePlan plan) {
        if (plan == null) return 0;
        switch (plan) {
            case FREE_5YEAR: return 5000;
            case COPPER: return 1000;
            case SILVER: return 2000;
            case GOLDEN: return 5000;
            case PLATINUM: return 10000;
            case DIAMOND:
            case DIMAND: return 15000;
            default: return 0;
        }
    }

    /**
     * Primary sort tier — guarantees Diamond always ranks above Platinum,
     * Platinum above Golden, etc., regardless of distance or work category.
     * Within the same tier, totalScore (proximity + work + grade) acts as tiebreaker.
     */
    private static int planTierRank(PackagePlan plan) {
        if (plan == null) return 0;
        switch (plan) {
            case DIAMOND:   return 7;
            case DIMAND:    return 7;
            case PLATINUM:  return 6;
            case GOLDEN:    return 5;
            case SILVER:    return 4;
            case COPPER:    return 3;
            case FREE_5YEAR:return 2;
            case BASIC:     return 1;
            default:        return 0;
        }
    }

    private MatchedContractorResponse toResponse(Contractor c, Double distKm, double score) {
        MatchedContractorResponse r = new MatchedContractorResponse();
        r.setId(c.getId());
        r.setContractorName(c.getContractorName());
        r.setFirmName(c.getFirmName());
        
        // Match Score calculation (normalized to 0-100% based on max 100,000 pts)
        int pct = (int) Math.round((score / 100000.0) * 100.0);
        r.setMatchScore(Math.max(1, Math.min(100, pct)));

        r.setPincode(c.getPincode());
        r.setDistrict(c.getDistrict());
        r.setGrade(c.getGrade());
        r.setPackageName(planLabel(c));
        r.setPackageAmount(c.getPackageAmount());
        r.setDistanceKm(distKm);
        r.setExperienceYears(c.getExperienceYears());
        r.setWorkCategories(c.getWorkCategories());
        r.setSubscriptionActive(c.isSubscriptionActive());
        r.setTotalFinals(c.getTotalFinals());
        r.setTotalLeadsSent(c.getTotalLeadsSent());
        r.setHotLeadsSent(c.getHotLeadsSent());
        r.setWarmLeadsSent(c.getWarmLeadsSent());
        r.setColdLeadsSent(c.getColdLeadsSent());
        r.setTotalLeadsAccepted(c.getTotalLeadsAccepted());
        r.setSubscriptionExpiry(c.getSubscriptionExpiry());
        r.setTotalInterestedLeads(c.getTotalInterestedLeads());
        
        if (c.getCurrentPackage() != null && c.getCurrentPackage().getColor() != null && !c.getCurrentPackage().getColor().trim().isEmpty()) {
            r.setPackageColor(c.getCurrentPackage().getColor());
        } else if (c.getPackagePlan() != null) {
            r.setPackageColor(c.getPackagePlan().getDefaultColor());
        } else {
            r.setPackageColor("#ffffff"); // default background color
        }
        
        return r;
    }

    private String planLabel(Contractor c) {
        // Prefer currentPackage.planType (authoritative) over the packagePlan column (can be stale/null)
        PackagePlan plan = (c.getCurrentPackage() != null && c.getCurrentPackage().getPlanType() != null)
                ? c.getCurrentPackage().getPlanType()
                : c.getPackagePlan();
        if (plan == null) return "Basic";
        switch (plan) {
            case BASIC:      return "Basic";
            case FREE_5YEAR: return "Free 5-Year";
            case COPPER:     return "Copper Pack";
            case SILVER:     return "Silver Pack";
            case GOLDEN:     return "Golden Pack";
            case PLATINUM:   return "Platinum Pack";
            case DIAMOND:    return "Diamond Pack";
            case DIMAND:     return "Diamond Pack";
            default:         return "Basic";
        }
    }

    public static class ScoredContractor {
        public final Contractor contractor;
        public final Double distanceKm;
        public final double totalScore;
        public final int tierRank; // Package tier: Diamond=7, Platinum=6, ... Basic=0

        public ScoredContractor(Contractor c, Double d, double s, int tier) {
            this.contractor = c;
            this.distanceKm = d;
            this.totalScore = s;
            this.tierRank = tier;
        }

        public double getTotalScore() { return totalScore; }
        public int getTierRank()     { return tierRank; }
    }
}
