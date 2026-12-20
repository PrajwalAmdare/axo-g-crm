package com.axog.crm.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AddressSanitizer {

    private static final Pattern PINCODE_PATTERN = Pattern.compile("\\b(\\d{6})\\b");
    private static final Pattern MULTI_COMMA_PATTERN = Pattern.compile("\\s*,(\\s*,)+\\s*");
    private static final Pattern ADMINISTRATIVE_SUFFIXES = Pattern.compile("(?i)\\s+(division|urban|rural|tahsil|tehsil|taluka|district)$");
    private static final Pattern ADMINISTRATIVE_PREFIXES = Pattern.compile("(?i)^district\\s+");

    /**
     * Sanitizes a street address by removing redundant trailing district, state, country,
     * and pincode suffixes (commonly caused by Nominatim display_name or concatenated user inputs).
     */
    public static String sanitizeStreetAddress(String address, String district, String state, String pincode) {
        if (address == null) return null;
        String cleaned = address.trim();
        if (cleaned.isEmpty()) return "";

        // Remove trailing country
        cleaned = cleaned.replaceAll("(?i),?\\s*India\\s*$", "").trim();

        // Remove trailing pincode if matching or any 6-digit pin at the very end
        if (pincode != null && !pincode.trim().isEmpty()) {
            cleaned = cleaned.replaceAll("(?i),?\\s*" + Pattern.quote(pincode.trim()) + "\\s*$", "").trim();
        }
        cleaned = cleaned.replaceAll(",?\\s*\\b\\d{6}\\b\\s*$", "").trim();

        // Remove trailing state
        if (state != null && !state.trim().isEmpty()) {
            cleaned = cleaned.replaceAll("(?i),?\\s*" + Pattern.quote(state.trim()) + "\\s*$", "").trim();
        }

        // Loop to remove any multiple trailing district references (e.g. "... Pune, Pune District")
        String cleanDist = cleanDistrictName(district);
        boolean changed = true;
        while (changed) {
            String before = cleaned;
            if (district != null && !district.trim().isEmpty()) {
                cleaned = cleaned.replaceAll("(?i),?\\s*" + Pattern.quote(district.trim()) + "\\s*$", "").trim();
            }
            if (cleanDist != null && !cleanDist.isEmpty()) {
                cleaned = cleaned.replaceAll("(?i),?\\s*" + Pattern.quote(cleanDist) + "\\s*District\\s*$", "").trim();
                cleaned = cleaned.replaceAll("(?i),?\\s*" + Pattern.quote(cleanDist) + "\\s*$", "").trim();
            }
            cleaned = cleaned.replaceAll("(?i),?\\s*(urban|rural|division|district)\\s*$", "").trim();
            changed = !cleaned.equals(before);
        }

        // Remove redundant commas and spaces
        cleaned = MULTI_COMMA_PATTERN.matcher(cleaned).replaceAll(", ");
        cleaned = cleaned.replaceAll("^[,\\s]+|[,\\s]+$", "");

        if (cleaned.isEmpty()) {
            return cleanDist != null && !cleanDist.isEmpty() ? cleanDist : "";
        }

        return deduplicateCityDistrict(cleaned, district);
    }

    /**
     * Returns true if two district strings resolve to the same canonical district name
     * (case-insensitive, stripping suffixes such as "District" or "Division").
     */
    public static boolean isSameDistrict(String districtA, String districtB) {
        if (districtA == null || districtB == null) {
            return false;
        }
        String cleanA = cleanDistrictName(districtA);
        String cleanB = cleanDistrictName(districtB);
        return cleanA != null && !cleanA.isEmpty()
                && cleanB != null && !cleanB.isEmpty()
                && cleanA.equalsIgnoreCase(cleanB);
    }

    /**
     * Normalizes district name by converting "Pune District" to "Pune" and stripping
     * administrative suffixes/prefixes so it accurately matches official database district names.
     */
    public static String cleanDistrictName(String rawDistrict) {
        if (rawDistrict == null) return null;
        String dist = rawDistrict.trim();
        if (dist.isEmpty()) return "";

        // Specifically normalize "Pune District" or any case/punctuation variant to "Pune"
        String stripped = dist.replaceAll("(?i)[^a-z]", "");
        if (stripped.equalsIgnoreCase("punedistrict") || stripped.equalsIgnoreCase("pune")) {
            return "Pune";
        }

        // Remove surrounding parentheses if any e.g. "Pune (District)"
        dist = dist.replaceAll("(?i)\\(\\s*district\\s*\\)", "").trim();

        // Strip leading administrative prefix e.g. "District Pune"
        dist = ADMINISTRATIVE_PREFIXES.matcher(dist).replaceAll("").trim();

        // Strip trailing administrative suffixes like "District", "Division", "Urban", etc.
        Matcher matcher = ADMINISTRATIVE_SUFFIXES.matcher(dist);
        while (matcher.find()) {
            dist = matcher.replaceAll("").trim();
            matcher = ADMINISTRATIVE_SUFFIXES.matcher(dist);
        }

        // Final check for Pune
        if (dist.equalsIgnoreCase("pune")) {
            return "Pune";
        }

        return dist;
    }

    /**
     * Normalizes a comma-separated list of districts (e.g. serviceDistricts or assignedDistricts),
     * converting "Pune District" to "Pune" and deduplicating entries.
     */
    public static String normalizeDistrictsList(String rawDistricts) {
        if (rawDistricts == null) return null;
        String trimmed = rawDistricts.trim();
        if (trimmed.isEmpty()) return "";

        String[] parts = trimmed.split(",");
        List<String> cleaned = new ArrayList<>();
        Set<String> seenLower = new LinkedHashSet<>();

        for (String p : parts) {
            String c = cleanDistrictName(p);
            if (c != null && !c.isEmpty()) {
                String lower = c.toLowerCase();
                if (!seenLower.contains(lower)) {
                    seenLower.add(lower);
                    cleaned.add(c);
                }
            }
        }
        return String.join(",", cleaned);
    }

    /**
     * Deduplicates city and district tokens in any address string so that city and district
     * are never duplicated in API responses (e.g. "Pune, Pune District" or "Pune, Pune" -> "Pune").
     */
    public static String deduplicateCityDistrict(String address, String district) {
        if (address == null) return null;
        String clean = address.trim();
        if (clean.isEmpty()) return "";

        // Normalize any "Pune District" in text to "Pune"
        clean = clean.replaceAll("(?i)\\bPune\\s+District\\b", "Pune");
        clean = clean.replaceAll("(?i)\\bDistrict\\s+Pune\\b", "Pune");

        String cleanDist = cleanDistrictName(district);
        if (cleanDist != null && !cleanDist.isEmpty()) {
            clean = clean.replaceAll("(?i)\\b" + Pattern.quote(cleanDist) + "\\s+District\\b", cleanDist);
        }

        // Split into comma-separated segments
        String[] segments = clean.split(",");
        List<String> resultSegments = new ArrayList<>();
        Set<String> seenLower = new LinkedHashSet<>();

        for (String seg : segments) {
            String trimmed = seg.trim();
            if (trimmed.isEmpty()) continue;

            // Normalize segment if it ends with " District"
            String normalizedSeg = cleanDistrictName(trimmed);
            if (normalizedSeg == null || normalizedSeg.isEmpty()) {
                normalizedSeg = trimmed;
            }

            String lower = normalizedSeg.toLowerCase();
            if (seenLower.contains(lower)) {
                continue; // Skip duplicate segment (e.g. second "Pune")
            }

            seenLower.add(lower);
            resultSegments.add(normalizedSeg);
        }

        if (resultSegments.isEmpty()) {
            return cleanDist != null ? cleanDist : "";
        }

        return String.join(", ", resultSegments);
    }

    /**
     * Formats a clean full address by concatenating unique address components,
     * ensuring no duplicate pin code, duplicate district, or duplicate state occurs.
     */
    public static String formatFullAddress(String streetAddress, String landmark, String area,
                                           String district, String state, String pincode) {
        String cleanStreet = sanitizeStreetAddress(streetAddress, district, state, pincode);
        String cleanDist = cleanDistrictName(district);

        List<String> parts = new ArrayList<>();
        if (cleanStreet != null && !cleanStreet.isEmpty()) parts.add(cleanStreet);
        if (landmark != null && !landmark.trim().isEmpty()) {
            String lm = landmark.trim();
            if (cleanStreet == null || !cleanStreet.toLowerCase().contains(lm.toLowerCase())) {
                parts.add(lm);
            }
        }
        if (area != null && !area.trim().isEmpty()) {
            String ar = area.trim();
            if (cleanStreet == null || !cleanStreet.toLowerCase().contains(ar.toLowerCase())) {
                parts.add(ar);
            }
        }
        if (cleanDist != null && !cleanDist.isEmpty()) {
            if (cleanStreet == null || !cleanStreet.toLowerCase().contains(cleanDist.toLowerCase())) {
                parts.add(cleanDist);
            }
        }
        if (state != null && !state.trim().isEmpty()) {
            String st = state.trim();
            if (cleanStreet == null || !cleanStreet.toLowerCase().contains(st.toLowerCase())) {
                parts.add(st);
            }
        }
        if (pincode != null && !pincode.trim().isEmpty()) {
            parts.add(pincode.trim());
        }

        // Deduplicate case-insensitively
        List<String> uniqueParts = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String p : parts) {
            if (p != null && !p.trim().isEmpty()) {
                String lower = p.trim().toLowerCase();
                if (!seen.contains(lower)) {
                    seen.add(lower);
                    uniqueParts.add(p.trim());
                }
            }
        }

        return String.join(", ", uniqueParts);
    }

    /**
     * Expands an employee's district list into deduplicated, normalized lowercase tokens,
     * ignoring sentinel placeholders such as {@code __NEVER_MATCH__}.
     */
    public static List<String> expandLowerDistrictTokens(Collection<String> districts) {
        if (districts == null || districts.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> tokens = new LinkedHashSet<>();
        for (String d : districts) {
            if (d == null) continue;
            String raw = d.trim();
            if (raw.isEmpty() || "__NEVER_MATCH__".equalsIgnoreCase(raw) || "NONE".equalsIgnoreCase(raw)) {
                continue;
            }
            tokens.add(raw.toLowerCase());
            String clean = cleanDistrictName(raw);
            if (clean != null && !clean.trim().isEmpty()) {
                tokens.add(clean.trim().toLowerCase());
            }
        }
        return new ArrayList<>(tokens);
    }

    /**
     * Collects normalized lowercase district tokens from a contractor's primary district
     * and comma-separated {@code serviceDistricts}.
     */
    public static Set<String> extractContractorDistrictTokensLower(String primaryDistrict, String serviceDistricts) {
        Set<String> tokens = new LinkedHashSet<>();
        addDistrictToken(tokens, primaryDistrict);
        if (serviceDistricts != null && !serviceDistricts.trim().isEmpty()) {
            for (String part : serviceDistricts.split(",")) {
                addDistrictToken(tokens, part);
            }
        }
        return tokens;
    }

    private static void addDistrictToken(Set<String> out, String value) {
        if (value == null) return;
        String raw = value.trim();
        if (raw.isEmpty()) return;
        out.add(raw.toLowerCase());
        String clean = cleanDistrictName(raw);
        if (clean != null && !clean.trim().isEmpty()) {
            out.add(clean.trim().toLowerCase());
        }
    }

    /**
     * Returns true if a contractor's primary district or any entry in {@code serviceDistricts}
     * matches any district assigned to the admin.
     */
    public static boolean contractorServesAnyDistrict(
            String contractorDistrict, String serviceDistricts, Collection<String> allowedDistricts) {
        List<String> allowedTokens = expandLowerDistrictTokens(allowedDistricts);
        if (allowedTokens.isEmpty()) {
            return false;
        }
        Set<String> contractorTokens = extractContractorDistrictTokensLower(contractorDistrict, serviceDistricts);
        for (String allowed : allowedTokens) {
            if (contractorTokens.contains(allowed)) {
                return true;
            }
        }
        return false;
    }
}

