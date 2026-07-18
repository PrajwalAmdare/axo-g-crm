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
    public List<MatchedContractorResponse> matchByPincodeAndDistrict(
            String pincode, String district, String workCategory,
            Double leadLat, Double leadLng, String status) {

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
                .sorted(Comparator.comparingDouble(ScoredContractor::getTotalScore).reversed())
                .collect(Collectors.toList());

        // Step 3 — Limit results to top 50
        final String leadDistrict = district;
        return scored.stream()
                .limit(MAX_RESULTS)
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

        // 1. Work Category Match Boost (Massive boost to keep category matching primary)
        if (leadWork != null && !leadWork.isEmpty() && c.getWorkCategories() != null) {
            if (c.getWorkCategories().toLowerCase().contains(leadWork.toLowerCase())) {
                totalScore += 500000.0;
            }
        }

        // 2. Active Contractor Boost (Groups all ACTIVE contractors above LAZY_PROFILE)
        if (c.getStatus() == com.axog.crm.enums.ContractorStatus.ACTIVE) {
            totalScore += 100000.0;
        }

        // 3. Proximity / Km Score (40% Weight = max 4,000 pts)
        double scoreKm = 0.0;
        if (distKm != null) {
            // Deduct points based on distance up to 150km
            scoreKm = 4000.0 * (1.0 - (distKm / 150.0));
            if (scoreKm < 0.0) scoreKm = 0.0;
        }

        // 4. Grade Score (30% Weight = max 3,000 pts)
        double scoreGrade = 3000.0 * ((c.getGrade() != null ? c.getGrade() : 1) / 5.0);

        // 5. Package Plan / Amount Score (20% Weight = max 2,000 pts)
        double scorePackage = 0.0;
        PackagePlan plan = c.getPackagePlan() != null ? c.getPackagePlan() : PackagePlan.BASIC;
        int amt = c.getPackageAmount() != null ? c.getPackageAmount() : 0;

        if (plan == PackagePlan.DIMAND || plan == PackagePlan.PLATINUM) {
            scorePackage = 2000.0;
        } else if (plan == PackagePlan.GOLDEN || plan == PackagePlan.PREMIUM || (plan == PackagePlan.CUSTOM && amt >= 5000)) {
            scorePackage = 1500.0;
        } else if (plan == PackagePlan.SILVER || plan == PackagePlan.STANDARD || (plan == PackagePlan.CUSTOM && amt >= 2000)) {
            scorePackage = 1000.0;
        } else if (plan == PackagePlan.COPPER) {
            scorePackage = 500.0;
        } else if (plan == PackagePlan.FREE_5YEAR) {
            scorePackage = 300.0;
        }

        // 6. Lazy Profile Penalty (-10% Weight = -1,000 pts)
        double penaltyLazy = 0.0;
        if (c.getStatus() == com.axog.crm.enums.ContractorStatus.LAZY_PROFILE) {
            penaltyLazy = -1000.0;
        }

        totalScore += scoreKm + scoreGrade + scorePackage + penaltyLazy;

        return new ScoredContractor(c, distKm, totalScore);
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
            case PREMIUM: return 5000;
            case STANDARD: return 2000;
            case CUSTOM: return 3000;
            case COPPER: return 1000;
            case SILVER: return 2000;
            case GOLDEN: return 5000;
            case PLATINUM: return 10000;
            case DIMAND: return 15000;
            default: return 0;
        }
    }

    private MatchedContractorResponse toResponse(Contractor c, Double distKm, double score) {
        MatchedContractorResponse r = new MatchedContractorResponse();
        r.setId(c.getId());
        r.setContractorName(c.getContractorName());
        r.setFirmName(c.getFirmName());
        
        // Match Score calculation (normalized to 0-100)
        // Premium (100k) + Work (20k) + Pincode (10k) + Grade (5k) = ~135k max
        int pct = (int) Math.round((score / 135000.0) * 100.0);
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
        r.setSubscriptionExpiry(c.getSubscriptionExpiry());
        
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
        PackagePlan plan = c.getPackagePlan();
        if (plan == null) return "Basic";
        switch (plan) {
            case FREE_5YEAR: return "Free 5-Year";
            case PREMIUM: return "Premium (₹5K)";
            case STANDARD: return "Standard (₹2K)";
            case CUSTOM: return "Custom (₹" + (c.getPackageAmount() != null ? c.getPackageAmount() : 0) + ")";
            case COPPER: return "Copper Pack";
            case SILVER: return "Silver Pack";
            case GOLDEN: return "Golden Pack";
            case PLATINUM: return "Platinum Pack";
            case DIMAND: return "Dimand Pack";
            default: return "Basic";
        }
    }

    private static class ScoredContractor {
        final Contractor contractor;
        final Double distanceKm;
        final double totalScore;

        ScoredContractor(Contractor c, Double d, double s) {
            this.contractor = c;
            this.distanceKm = d;
            this.totalScore = s;
        }

        double getTotalScore() { return totalScore; }
    }
}