package com.axog.crm.util;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Utility for robust geographic distance calculations between leads and contractors.
 * Uses the spherical Earth Haversine formula (mean radius R = 6371.0 km).
 * Ensures coordinates are valid (-90..90 for lat, -180..180 for lng, not Null Island 0,0).
 * Rounds all computed distances to 1 decimal place.
 * Returns null if any coordinate is missing or invalid.
 */
public final class DistanceCalculator {

    public static final double EARTH_RADIUS_KM = 6371.0;

    private DistanceCalculator() {
        // Utility class
    }

    /**
     * Checks if a coordinate pair is non-null and geographically valid.
     * Rejects NaN, Infinities, out-of-range degrees, and Null Island (0.0, 0.0).
     */
    public static boolean isValidCoordinate(Double lat, Double lng) {
        if (lat == null || lng == null) {
            return false;
        }
        if (Double.isNaN(lat) || Double.isNaN(lng) || Double.isInfinite(lat) || Double.isInfinite(lng)) {
            return false;
        }
        if (lat < -90.0 || lat > 90.0) {
            return false;
        }
        if (lng < -180.0 || lng > 180.0) {
            return false;
        }
        // Exclude Null Island (0,0) which indicates uninitialized / placeholder data
        if (Math.abs(lat) < 1e-4 && Math.abs(lng) < 1e-4) {
            return false;
        }
        return true;
    }

    public static boolean isValidCoordinate(BigDecimal lat, BigDecimal lng) {
        if (lat == null || lng == null) {
            return false;
        }
        return isValidCoordinate(lat.doubleValue(), lng.doubleValue());
    }

    /**
     * Calculates Haversine distance in kilometers between two valid geographic points.
     * Formula:
     *   dLat = rad(lat2 - lat1)
     *   dLng = rad(lng2 - lng1)
     *   a = sin²(dLat/2) + cos(rad(lat1)) * cos(rad(lat2)) * sin²(dLng/2)
     *   c = 2 * atan2(√a, √(1-a))
     *   d = R * c
     *
     * @return Raw distance in kilometers (unrounded).
     */
    public static double haversineRaw(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2.0) * Math.sin(dLng / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Computes distance in kilometers between two points rounded to 1 decimal place.
     * Returns null if any coordinate is missing or invalid.
     */
    public static Double calculateDistanceKm(Double lat1, Double lng1, Double lat2, Double lng2) {
        if (!isValidCoordinate(lat1, lng1) || !isValidCoordinate(lat2, lng2)) {
            return null;
        }
        double raw = haversineRaw(lat1, lng1, lat2, lng2);
        return BigDecimal.valueOf(raw)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public static Double calculateDistanceKm(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) {
            return null;
        }
        return calculateDistanceKm(lat1.doubleValue(), lng1.doubleValue(), lat2.doubleValue(), lng2.doubleValue());
    }

    /**
     * Computes distance between a customer's live site location on a lead
     * and a contractor's service location.
     * Returns null if either entity or either coordinate pair is missing/invalid.
     */
    public static Double calculateDistanceKm(Lead lead, Contractor contractor) {
        if (lead == null || contractor == null) {
            return null;
        }
        return calculateDistanceKm(
                lead.getLatitude(), lead.getLongitude(),
                contractor.getLatitude(), contractor.getLongitude()
        );
    }

    /**
     * Helper to format a distance into human-readable text (e.g. "5.2 km away").
     * Returns null if distanceKm is null.
     */
    public static String formatDistanceText(Double distanceKm) {
        if (distanceKm == null) {
            return null;
        }
        return String.format(Locale.US, "%.1f km away", distanceKm);
    }
}
