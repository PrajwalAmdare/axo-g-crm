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
    @Autowired
    private GoogleMapsService googleMapsService;
    @Autowired
    private SettingsService settingsService;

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
                    MatchedContractorResponse r = toResponse(s.contractor, s.distanceKm, s.totalScore, s.roadDuration, s.isRoadDistance);
                    // If contractor matched via serviceDistricts (their primary district is different
                    // from the lead's district), hide the distance — showing distance from their home
                    // district to the lead would be misleading since they've explicitly opted into
                    // serving this district.
                    if (leadDistrict != null && !leadDistrict.isEmpty()
                            && s.contractor.getDistrict() != null
                            && !s.contractor.getDistrict().equalsIgnoreCase(leadDistrict)
                            && isServiceDistrictMatch(s.contractor.getServiceDistricts(), leadDistrict)) {
                        r.setDistanceKm(null);
                        r.setRoadDuration(null);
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

        // Step 2 — Initial Haversine scoring and radius filtering (0 API Calls, ₹0 Cost)
        List<ScoredContractor> scored = candidates.stream()
                .map(c -> calculateScore(c, leadLat, leadLng, pincode, workCategory))
                // Primary sort: contractors with isLazy = true sorted to the bottom (false before true)
                // Secondary sort: package tier descending (Diamond always before Platinum, etc.)
                // Tertiary sort: within same tier, sort by detail score descending (proximity, work, grade)
                .sorted(Comparator
                        .<ScoredContractor, Boolean>comparing(s -> Boolean.TRUE.equals(s.contractor.getIsLazy()))
                        .thenComparing((s1, s2) -> Integer.compare(s2.getTierRank(), s1.getTierRank()))
                        .thenComparing((s1, s2) -> Double.compare(s2.getTotalScore(), s1.getTotalScore())))
                .collect(Collectors.toList());

        // Step 3 — Budget-Optimized Stage 2: Road Distance via Google Routes API
        // Only queries Google Routes API for top candidates within radius (e.g. 5–15 km)
        // Uses batch computeRouteMatrix (1 API call for all nearby contractors) + 24hr caching
        if (leadLat != null && leadLng != null && googleMapsService != null && googleMapsService.isRoutesApiEnabled()) {
            double radiusKm = 15.0;
            try {
                radiusKm = Double.parseDouble(settingsService.getConfig("routes_radius_km", "15"));
            } catch (Exception ignored) {}

            int maxRoutesCall = 10;
            try {
                maxRoutesCall = Integer.parseInt(settingsService.getConfig("routes_max_contractors", "10"));
            } catch (Exception ignored) {}

            final double filterRadius = radiusKm;
            List<ScoredContractor> nearbyCandidates = scored.stream()
                    .filter(s -> s.distanceKm != null && s.distanceKm <= filterRadius)
                    .limit(maxRoutesCall)
                    .collect(Collectors.toList());

            // If no contractor is within 15km, fallback to closest ones within 35km
            if (nearbyCandidates.isEmpty()) {
                nearbyCandidates = scored.stream()
                        .filter(s -> s.distanceKm != null && s.distanceKm <= 35.0)
                        .limit(maxRoutesCall)
                        .collect(Collectors.toList());
            }

            if (!nearbyCandidates.isEmpty()) {
                List<GoogleMapsService.TargetLocation> targetLocations = new ArrayList<>();
                for (ScoredContractor s : nearbyCandidates) {
                    if (s.contractor.getLatitude() != null && s.contractor.getLongitude() != null) {
                        targetLocations.add(new GoogleMapsService.TargetLocation(
                                s.contractor.getId(),
                                s.contractor.getLatitude().doubleValue(),
                                s.contractor.getLongitude().doubleValue()));
                    }
                }

                if (!targetLocations.isEmpty()) {
                    // Single batch Routes API call for all nearby contractors
                    Map<Long, GoogleMapsService.RoadDistanceResult> roadResults =
                            googleMapsService.computeBatchRoadDistances(leadLat, leadLng, targetLocations);

                    if (!roadResults.isEmpty()) {
                        for (ScoredContractor s : nearbyCandidates) {
                            GoogleMapsService.RoadDistanceResult rr = roadResults.get(s.contractor.getId());
                            if (rr != null) {
                                s.distanceKm = rr.getDistanceKm();
                                s.roadDuration = rr.getDurationText();
                                s.isRoadDistance = true;

                                // Recalculate score with exact driving distance
                                s.totalScore = computeScorePoints(s.contractor, s.distanceKm, pincode, workCategory);
                            }
                        }

                        // Re-sort after accurate road distance calculation
                        scored.sort(Comparator
                                .<ScoredContractor, Boolean>comparing(s -> Boolean.TRUE.equals(s.contractor.getIsLazy()))
                                .thenComparing((s1, s2) -> Integer.compare(s2.getTierRank(), s1.getTierRank()))
                                .thenComparing((s1, s2) -> Double.compare(s2.getTotalScore(), s1.getTotalScore())));
                    }
                }
            }
        }

        // Step 4 — Limit results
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
        if (c.getLatitude() != null && c.getLongitude() != null) {
            distKm = com.axog.crm.util.DistanceCalculator.calculateDistanceKm(
                    leadLat, leadLng,
                    c.getLatitude().doubleValue(), c.getLongitude().doubleValue());
        }

        double totalScore = computeScorePoints(c, distKm, leadPincode, leadWork);

        PackagePlan plan = (c.getCurrentPackage() != null && c.getCurrentPackage().getPlanType() != null)
                ? c.getCurrentPackage().getPlanType()
                : (c.getPackagePlan() != null ? c.getPackagePlan() : PackagePlan.COPPER);
        int tierRank = planTierRank(plan);

        return new ScoredContractor(c, distKm, totalScore, tierRank);
    }

    private double computeScorePoints(Contractor c, Double distKm, String leadPincode, String leadWork) {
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
        if (c.getStatus() == com.axog.crm.enums.ContractorStatus.LAZY_PROFILE || Boolean.TRUE.equals(c.getIsLazy())) {
            penaltyLazy = -10000.0;
        }

        return totalScore + scoreKm + scoreGrade + scorePackage + penaltyLazy;
    }

    public static double haversineKm(double lat1, double lng1, double lat2, double lng2) {
        Double dist = com.axog.crm.util.DistanceCalculator.calculateDistanceKm(lat1, lng1, lat2, lng2);
        return dist != null ? dist : 0.0;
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

    private MatchedContractorResponse toResponse(Contractor c, Double distKm, double score, String roadDuration, Boolean isRoadDistance) {
        MatchedContractorResponse r = new MatchedContractorResponse();
        r.setId(c.getId());
        r.setContractorName(c.getContractorName());
        r.setName(c.getContractorName());
        r.setIsLazy(Boolean.TRUE.equals(c.getIsLazy()));
        r.setDisplayName(Boolean.TRUE.equals(c.getIsLazy())
                ? (c.getContractorName() != null ? c.getContractorName() : "") + " (Lazy Profile)"
                : c.getContractorName());
        r.setWarningLevel(c.getWarningLevel());
        r.setFirmName(c.getFirmName());
        
        // Match Score calculation (normalized to 0-100% based on max 100,000 pts)
        int pct = (int) Math.round((score / 100000.0) * 100.0);
        r.setMatchScore(Math.max(1, Math.min(100, pct)));

        r.setPincode(c.getPincode());
        r.setDistrict(com.axog.crm.util.AddressSanitizer.cleanDistrictName(c.getDistrict()));
        r.setGrade(c.getGrade());
        r.setPackageName(planLabel(c));
        r.setPackageAmount(c.getPackageAmount());
        r.setDistanceKm(distKm);
        r.setRoadDuration(roadDuration);
        r.setIsRoadDistance(isRoadDistance);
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
        public Double distanceKm;
        public double totalScore;
        public final int tierRank; // Package tier: Diamond=7, Platinum=6, ... Basic=0
        public String roadDuration;
        public Boolean isRoadDistance;

        public ScoredContractor(Contractor c, Double d, double s, int tier) {
            this.contractor = c;
            this.distanceKm = d;
            this.totalScore = s;
            this.tierRank = tier;
            this.roadDuration = null;
            this.isRoadDistance = false;
        }

        public double getTotalScore() { return totalScore; }
        public int getTierRank()     { return tierRank; }
    }
}
