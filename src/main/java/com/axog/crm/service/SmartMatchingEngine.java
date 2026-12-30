package com.axog.crm.service;

import com.axog.crm.dto.response.MatchedContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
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
    @Autowired
    private LeadAssignmentRepository assignRepo;

    @Transactional(readOnly = true)
    public List<MatchedContractorResponse> getMatchedContractors(Long leadId, String status) {
        Lead lead = leadRepo.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", leadId));

        Double leadLat = lead.getLatitude() != null ? lead.getLatitude().doubleValue() : null;
        Double leadLng = lead.getLongitude() != null ? lead.getLongitude().doubleValue() : null;

        List<MatchedContractorResponse> matched = matchByPincodeAndDistrict(
                lead.getPincode(),
                lead.getDistrict(),
                lead.getConstructionWork(),
                leadLat,
                leadLng,
                status);

        if (assignRepo == null) {
            return matched;
        }

        List<LeadAssignment> assignments = assignRepo.findByLeadIdOrderByCreatedAtDesc(leadId);
        if (assignments == null || assignments.isEmpty()) {
            return matched;
        }

        Set<Long> matchedIds = new HashSet<>();
        for (MatchedContractorResponse m : matched) {
            if (m.getId() != null) {
                matchedIds.add(m.getId());
            }
        }

        Set<Long> activeAssignedIds = new HashSet<>();
        List<MatchedContractorResponse> missingAssigned = new ArrayList<>();
        Set<Long> seenMissing = new HashSet<>();
        boolean unrestrictedStatus = (status == null || status.trim().isEmpty());

        for (LeadAssignment a : assignments) {
            if (a.getStatus() == AssignmentStatus.RECALLED || a.getContractor() == null) {
                continue;
            }
            Contractor c = a.getContractor();
            Long cid = c.getId();
            activeAssignedIds.add(cid);

            if (!matchedIds.contains(cid) && seenMissing.add(cid)) {
                ContractorStatus effStatus = c.getEffectiveStatus();
                if (unrestrictedStatus || (effStatus != null && effStatus.name().equalsIgnoreCase(status.trim()))) {
                    ScoredContractor sc = calculateScore(c, leadLat, leadLng, lead.getPincode(), lead.getConstructionWork());
                    MatchedContractorResponse r = buildMatchedResponseForLead(sc, lead.getDistrict());
                    r.setAlreadyAssigned(true);
                    missingAssigned.add(r);
                }
            }
        }

        for (MatchedContractorResponse m : matched) {
            m.setAlreadyAssigned(activeAssignedIds.contains(m.getId()));
        }

        if (missingAssigned.isEmpty()) {
            return matched;
        }

        hydrateLiveMetrics(missingAssigned);

        // Surface already-assigned inactive contractors cleanly within same-district vs other-district order
        List<MatchedContractorResponse> combined = new ArrayList<>(missingAssigned.size() + matched.size());
        for (MatchedContractorResponse m : missingAssigned) {
            if (!Boolean.TRUE.equals(m.getOtherDistrict())) combined.add(m);
        }
        for (MatchedContractorResponse m : matched) {
            if (!Boolean.TRUE.equals(m.getOtherDistrict())) combined.add(m);
        }
        for (MatchedContractorResponse m : missingAssigned) {
            if (Boolean.TRUE.equals(m.getOtherDistrict())) combined.add(m);
        }
        for (MatchedContractorResponse m : matched) {
            if (Boolean.TRUE.equals(m.getOtherDistrict())) combined.add(m);
        }
        return combined;
    }

    /**
     * RANKING ENGINE
     * Priority:
     * 1. Distance First Preference (Closest contractors ranked at the top, lower km first)
     * 2. Package Tier (Diamond > Platinum > Golden > Silver > Copper > Free) as tie-breaker for same distance
     * 3. Total Match Score (Active Status, Rating/Grade, Package Amount; Work Category Match = 0 pts)
     * 4. Lazy Profiles pushed to the bottom
     */
    @Transactional(readOnly = true)
    public List<MatchedContractorResponse> matchByPincodeAndDistrict(
            String pincode, String district, String workCategory,
            Double leadLat, Double leadLng, String status) {

        List<ScoredContractor> scored = matchAndScore(pincode, district, workCategory, leadLat, leadLng, status, MAX_RESULTS);

        final String leadDistrict = district;
        List<MatchedContractorResponse> responses = scored.stream()
                .map(s -> buildMatchedResponseForLead(s, leadDistrict))
                .collect(Collectors.toList());
        hydrateLiveMetrics(responses);
        return responses;
    }

    private void hydrateLiveMetrics(List<MatchedContractorResponse> responses) {
        if (responses == null || responses.isEmpty() || assignRepo == null) {
            return;
        }
        Map<Long, List<MatchedContractorResponse>> byId = new LinkedHashMap<>();
        for (MatchedContractorResponse r : responses) {
            if (r != null && r.getId() != null) {
                r.setTotalFinals(0);
                r.setTotalLeadsSent(0);
                r.setHotLeadsSent(0);
                r.setWarmLeadsSent(0);
                r.setColdLeadsSent(0);
                r.setTotalLeadsAccepted(0);
                r.setTotalInterestedLeads(0);
                byId.computeIfAbsent(r.getId(), k -> new ArrayList<>()).add(r);
            }
        }
        if (byId.isEmpty()) {
            return;
        }
        List<Object[]> rows = assignRepo.summarizeActiveMetricsByContractor(new ArrayList<>(byId.keySet()));
        if (rows == null) {
            return;
        }
        for (Object[] row : rows) {
            if (row == null || row[0] == null) {
                continue;
            }
            List<MatchedContractorResponse> matches = byId.get(((Number) row[0]).longValue());
            if (matches == null) {
                continue;
            }
            int assigned = toIntMetric(row[1]);
            int accepted = toIntMetric(row[2]);
            int interested = toIntMetric(row[3]);
            int finals = toIntMetric(row[4]);
            int hot = toIntMetric(row[5]);
            int warm = toIntMetric(row[6]);
            int cold = toIntMetric(row[7]);
            for (MatchedContractorResponse r : matches) {
                r.setTotalLeadsSent(assigned);
                r.setTotalLeadsAccepted(accepted);
                r.setTotalInterestedLeads(interested);
                r.setTotalFinals(finals);
                r.setHotLeadsSent(hot);
                r.setWarmLeadsSent(warm);
                r.setColdLeadsSent(cold);
            }
        }
    }

    private static int toIntMetric(Object val) {
        return val instanceof Number ? ((Number) val).intValue() : 0;
    }

    private MatchedContractorResponse buildMatchedResponseForLead(ScoredContractor s, String leadDistrict) {
        MatchedContractorResponse r = toResponse(s.contractor, s.distanceKm, s.totalScore, s.roadDuration, s.isRoadDistance);
        r.setOutOfRadius(s.outOfRadius);
        r.setServiceRadiusKm(s.serviceRadiusKm != null ? s.serviceRadiusKm : getConfiguredRadiusKm());
        boolean otherDist = isOtherDistrictContractor(s.contractor, leadDistrict);
        r.setOtherDistrict(otherDist);
        // If contractor matched via serviceDistricts (their primary district is different
        // from the lead's district), hide the distance — showing distance from their home
        // district to the lead would be misleading since they've explicitly opted into
        // serving this district.
        if (otherDist && isServiceDistrictMatch(s.contractor.getServiceDistricts(), leadDistrict)) {
            r.setDistanceKm(null);
            r.setRoadDuration(null);
        }
        return r;
    }

    private static boolean isOtherDistrictContractor(Contractor c, String leadDistrict) {
        if (c == null || leadDistrict == null || leadDistrict.trim().isEmpty()) {
            return false;
        }
        return !com.axog.crm.util.AddressSanitizer.isSameDistrict(c.getDistrict(), leadDistrict);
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

        // Step 2 — Initial Haversine scoring and radius filtering (Same District first, then Distance First Preference)
        List<ScoredContractor> scored = candidates.stream()
                .map(c -> calculateScore(c, leadLat, leadLng, pincode, workCategory))
                .sorted(getMatchingComparator(pincode, district))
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

                        // Re-sort after accurate road distance calculation (Same District first, then Distance First Preference)
                        scored.sort(getMatchingComparator(pincode, district));
                    }
                }
            }
        }

        double maxRadiusKm = getConfiguredRadiusKm();

        // Step 4 — Mark radius flags so CRM displays Out-of-Radius warnings cleanly
        // (Strict enforcement when enforce_matching_radius=true is applied on lead assignment)
        List<ScoredContractor> finalScored = new ArrayList<>();
        for (ScoredContractor s : scored) {
            boolean out = s.distanceKm != null && s.distanceKm > maxRadiusKm;
            s.outOfRadius = out;
            s.serviceRadiusKm = maxRadiusKm;
            finalScored.add(s);
        }

        // Return top results
        return finalScored.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    private double getConfiguredRadiusKm() {
        if (settingsService == null) return 100.0;
        try {
            double v = Double.parseDouble(settingsService.getConfig("matching_radius_km", "100").trim());
            return v > 0 ? v : 100.0;
        } catch (Exception e) {
            return 100.0;
        }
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

        double maxRadiusKm = getConfiguredRadiusKm();
        ScoredContractor r = new ScoredContractor(c, distKm, totalScore, tierRank);
        r.serviceRadiusKm = maxRadiusKm;
        r.outOfRadius = distKm != null && distKm > maxRadiusKm;
        return r;
    }

    /**
     * Reusable Comparator for Smart Matching:
     * 0. Same District First (contractors whose primary district matches lead's district before other-district contractors)
     * 1. Lazy Profiles always pushed to the bottom (false before true)
     * 2. Distance First Preference (closest contractors ranked first, lower km first)
     * 3. Package Tier Rank (Diamond > Platinum > Golden > Silver > Copper > Free) as tie-breaker for same distance
     * 4. Total Match Score as tertiary tie-breaker
     */
    private Comparator<ScoredContractor> getMatchingComparator(String leadPincode, String leadDistrict) {
        return (s1, s2) -> {
            // 0. Same District First (other-district contractors always rank below same-district contractors)
            boolean other1 = isOtherDistrictContractor(s1.contractor, leadDistrict);
            boolean other2 = isOtherDistrictContractor(s2.contractor, leadDistrict);
            if (other1 != other2) {
                return other1 ? 1 : -1;
            }

            // 1. Lazy Profiles always pushed to the bottom (false before true)
            boolean lazy1 = Boolean.TRUE.equals(s1.contractor.getIsLazy())
                    || s1.contractor.getStatus() == com.axog.crm.enums.ContractorStatus.LAZY_PROFILE;
            boolean lazy2 = Boolean.TRUE.equals(s2.contractor.getIsLazy())
                    || s2.contractor.getStatus() == com.axog.crm.enums.ContractorStatus.LAZY_PROFILE;
            if (lazy1 != lazy2) {
                return lazy1 ? 1 : -1;
            }

            // 2. Distance First Preference (closest contractors ranked first, lower km first)
            if (s1.distanceKm != null && s2.distanceKm != null) {
                double d1 = Math.round(s1.distanceKm * 10.0) / 10.0;
                double d2 = Math.round(s2.distanceKm * 10.0) / 10.0;
                int distCmp = Double.compare(d1, d2);
                if (distCmp != 0) {
                    return distCmp; // Closer contractor comes first!
                }
            } else if (s1.distanceKm != null) {
                return -1; // Contractors with known distance come before unknown
            } else if (s2.distanceKm != null) {
                return 1;
            } else if (leadPincode != null && !leadPincode.trim().isEmpty()) {
                // When coordinates are missing, exact pincode match is used as proximity proxy
                boolean p1 = leadPincode.trim().equals(s1.contractor.getPincode());
                boolean p2 = leadPincode.trim().equals(s2.contractor.getPincode());
                if (p1 != p2) {
                    return p1 ? -1 : 1;
                }
            }

            // 3. Secondary preference (tie-breaker for same distance): Package Tier (Diamond > Platinum > ...)
            int tierCmp = Integer.compare(s2.getTierRank(), s1.getTierRank());
            if (tierCmp != 0) {
                return tierCmp;
            }

            // 4. Tertiary preference: Total Match Score (Active Status, Grade, Package Amount)
            return Double.compare(s2.getTotalScore(), s1.getTotalScore());
        };
    }

    private double computeScorePoints(Contractor c, Double distKm, String leadPincode, String leadWork) {
        double totalScore = 0;

        // 1. Proximity / Distance Score (50% Weight = max 50,000 pts) - FIRST PREFERENCE
        double scoreKm = 0.0;
        if (distKm != null) {
            // Deduct points based on road/straight-line distance up to 60km
            scoreKm = 50000.0 * (1.0 - (distKm / 60.0));
            if (scoreKm < 0.0) scoreKm = 0.0;
        } else if (leadPincode != null && !leadPincode.trim().isEmpty() && leadPincode.trim().equals(c.getPincode())) {
            // If coordinates are missing but pincode matches exact locality
            scoreKm = 40000.0;
        } else {
            // General district match without exact coordinates
            scoreKm = 20000.0;
        }

        // Work Category Match: 0 pts (disabled per matching rules)

        // 2. Active Contractor Boost (20% Weight = 20,000 pts)
        if (c.getStatus() == com.axog.crm.enums.ContractorStatus.ACTIVE) {
            totalScore += 20000.0;
        }

        // 3. Package Plan / Amount Score (18% Weight = max 18,000 pts)
        double scorePackage = 0.0;
        // Prefer currentPackage.planType (authoritative) over the packagePlan column (can be stale)
        PackagePlan plan = (c.getCurrentPackage() != null && c.getCurrentPackage().getPlanType() != null)
                ? c.getCurrentPackage().getPlanType()
                : (c.getPackagePlan() != null ? c.getPackagePlan() : PackagePlan.COPPER);
        int amt = c.getPackageAmount() != null ? c.getPackageAmount() : 0;

        if (plan == PackagePlan.DIAMOND || plan == PackagePlan.DIMAND) {
            scorePackage = 18000.0;
        } else if (plan == PackagePlan.PLATINUM) {
            scorePackage = 15000.0;
        } else if (plan == PackagePlan.GOLDEN) {
            scorePackage = 12000.0;
        } else if (plan == PackagePlan.SILVER) {
            scorePackage = 9000.0;
        } else if (plan == PackagePlan.COPPER) {
            scorePackage = 6000.0;
        } else if (plan == PackagePlan.FREE_5YEAR) {
            scorePackage = 3000.0;
        }
        
        scorePackage += (amt / 20.0); // Adds a minor bump based on the exact amount paid

        // 4. Grade Score (12% Weight = max 12,000 pts)
        double scoreGrade = 12000.0 * ((c.getGrade() != null ? c.getGrade() : 0) / 5.0);

        // 5. Lazy Profile Penalty (-10% Weight = -10,000 pts)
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
     * Package tier rank used as secondary sort / tie-breaker when contractors
     * are at the same distance: Diamond=7, Platinum=6, Golden=5, Silver=4, Copper=3, Free=2, Basic=1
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
        boolean isLazy = Boolean.TRUE.equals(c.getIsLazy()) || c.getStatus() == ContractorStatus.LAZY_PROFILE;
        r.setIsLazy(isLazy);
        r.setLazyProfile(isLazy);
        r.setDisplayName(isLazy
                ? (c.getContractorName() != null ? c.getContractorName() : "") + " (Lazy Profile)"
                : c.getContractorName());
        r.setWarningLevel(c.getWarningLevel());
        r.setContractorStatus(c.getEffectiveStatus());
        r.setContractorStatusReason(c.getInactiveStatusReason());
        r.setContractorAvailable(c.isAvailable());
        r.setIsNewContractor(c.isNewContractor());
        r.setFirmName(c.getFirmName());
        
        // Match Score calculation (normalized to 0-100% based on max 100,000 pts)
        int pct = (int) Math.round((score / 100000.0) * 100.0);
        r.setMatchScore(Math.max(1, Math.min(100, pct)));

        r.setPincode(c.getPincode());
        r.setDistrict(com.axog.crm.util.AddressSanitizer.cleanDistrictName(c.getDistrict()));
        r.setGrade(c.getGrade());
        r.setGradeLabel(c.getGradeLabel());
        r.setDisplayGrade(c.getEffectiveGradeString());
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
        public Boolean outOfRadius;
        public Double serviceRadiusKm;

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
