package com.axog.crm.service;

import com.axog.crm.dto.response.MatchedContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SmartMatchingEngine {

    private static final int MAX_RESULTS = 50;
    private static final double FALLBACK_KM = 10.0; // expand if < 10 results

    @Autowired
    private ContractorRepository contractorRepo;
    @Autowired
    private LeadRepository leadRepo;

    // ─────────────────────────────────────────────────────────────────────
    // MAIN ENTRY: given a lead ID, return ranked contractors
    // ─────────────────────────────────────────────────────────────────────
    public List<MatchedContractorResponse> getMatchedContractors(Long leadId) {
        Lead lead = leadRepo.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead not found: " + leadId));

        return matchByPincodeAndDistrict(
                lead.getPincode(),
                lead.getDistrict(),
                lead.getLatitude() != null ? lead.getLatitude().doubleValue() : null,
                lead.getLongitude() != null ? lead.getLongitude().doubleValue() : null);
    }

    // ─────────────────────────────────────────────────────────────────────
    // CORE MATCHING LOGIC
    // Priority:
    // 1. Filter by pincode/district
    // 2. Sort: Grade DESC → PackageAmount DESC → Distance ASC
    // 3. If < 10 results, expand to wider district match
    // ─────────────────────────────────────────────────────────────────────
    public List<MatchedContractorResponse> matchByPincodeAndDistrict(
            String pincode, String district,
            Double leadLat, Double leadLng) {

        // Step 1 — Fetch candidates from DB (sorted by grade + package)
        List<Contractor> candidates = contractorRepo.findActiveMatchingContractors(
                district != null ? district : "",
                pincode != null ? pincode : "",
                PageRequest.of(0, 200) // get plenty, we'll sort in memory
        );

        // Step 2 — Score and sort each contractor
        List<ScoredContractor> scored = candidates.stream()
                .map(c -> score(c, leadLat, leadLng))
                .sorted(Comparator
                        .comparingInt(ScoredContractor::getGrade).reversed()
                        .thenComparingInt(ScoredContractor::getPackageAmount).reversed()
                        .thenComparingDouble(ScoredContractor::getDistanceKm))
                .collect(Collectors.toList());

        // Step 3 — If fewer than 10 results, do a broader district search
        if (scored.size() < 10) {
            List<Contractor> broader = contractorRepo.findActiveMatchingContractors(
                    district != null ? district : "",
                    "", // no pincode restriction
                    PageRequest.of(0, 200));
            Set<Long> existingIds = scored.stream()
                    .map(s -> s.contractor.getId())
                    .collect(Collectors.toSet());

            broader.stream()
                    .filter(c -> !existingIds.contains(c.getId()))
                    .map(c -> score(c, leadLat, leadLng))
                    .sorted(Comparator
                            .comparingInt(ScoredContractor::getGrade).reversed()
                            .thenComparingInt(ScoredContractor::getPackageAmount).reversed()
                            .thenComparingDouble(ScoredContractor::getDistanceKm))
                    .forEach(scored::add);
        }

        // Step 4 — Map to response (limit 50)
        return scored.stream()
                .limit(MAX_RESULTS)
                .map(s -> toResponse(s.contractor, s.distanceKm))
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────
    // HAVERSINE DISTANCE (km between two lat/lng points)
    // ─────────────────────────────────────────────────────────────────────
    public static double haversineKm(double lat1, double lng1,
            double lat2, double lng2) {
        final double R = 6371.0; // Earth radius km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                        * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double km = R * c;
        // Round to 1 decimal
        return Math.round(km * 10.0) / 10.0;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Package plan → sort weight (higher = better)
    // ─────────────────────────────────────────────────────────────────────
    private static int planWeight(PackagePlan plan) {
        if (plan == null)
            return 0;
        switch (plan) {
            case FREE_5YEAR:
                return 5000;
            case PREMIUM:
                return 5000;
            case STANDARD:
                return 2000;
            case CUSTOM:
                return 3000;
            default:
                return 0;
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Score a single contractor
    // ─────────────────────────────────────────────────────────────────────
    private ScoredContractor score(Contractor c, Double leadLat, Double leadLng) {
        double distKm = 0.0;
        if (leadLat != null && leadLng != null
                && c.getLatitude() != null
                && c.getLongitude() != null) {
            distKm = haversineKm(
                    leadLat, leadLng,
                    c.getLatitude().doubleValue(),
                    c.getLongitude().doubleValue());
        }
        int pkgAmt = c.getPackageAmount() != null ? c.getPackageAmount() : planWeight(c.getPackagePlan());
        return new ScoredContractor(c, c.getGrade(), pkgAmt, distKm);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Map to API response — MASKS phone number
    // ─────────────────────────────────────────────────────────────────────
    private MatchedContractorResponse toResponse(Contractor c, double distKm) {
        MatchedContractorResponse r = new MatchedContractorResponse();
        r.setId(c.getId());
        r.setName(c.getContractorName());
        r.setFirmName(c.getFirmName());
        r.setPincode(c.getPincode());
        r.setDistrict(c.getDistrict());
        r.setGrade(c.getGrade());
        r.setPackageName(planLabel(c.getPackagePlan(), c.getPackageAmount()));
        r.setPackageAmount(c.getPackageAmount());
        r.setDistanceKm(distKm > 0 ? distKm : null);
        r.setExperienceYears(c.getExperienceYears());
        r.setWorkCategories(c.getWorkCategories());
        r.setSubscriptionActive(c.isSubscriptionActive());
        r.setTotalFinals(c.getTotalFinals());
        return r;
    }

    private String planLabel(PackagePlan plan, Integer amt) {
        if (plan == null)
            return "Basic";
        switch (plan) {
            case FREE_5YEAR:
                return "Free 5-Year";
            case PREMIUM:
                return "Premium (₹5K)";
            case STANDARD:
                return "Standard (₹2K)";
            case CUSTOM:
                return "Custom (₹" + (amt != null ? amt : 0) + ")";
            default:
                return "Basic";
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Inner class for scoring
    // ─────────────────────────────────────────────────────────────────────
    private static class ScoredContractor {
        final Contractor contractor;
        final int grade;
        final int packageAmount;
        final double distanceKm;

        ScoredContractor(Contractor c, int g, int p, double d) {
            this.contractor = c;
            this.grade = g;
            this.packageAmount = p;
            this.distanceKm = d;
        }

        int getGrade() {
            return grade;
        }

        int getPackageAmount() {
            return packageAmount;
        }

        double getDistanceKm() {
            return distanceKm;
        }
    }
}