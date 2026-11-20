package com.axog.crm.service;

import com.axog.crm.util.DistanceCalculator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for Google Maps Platform integration (Routes API, Geocoding).
 * Highly optimized for minimal API calls and strict budget control:
 * 1. Checks in-memory cache first (24-hour TTL with 3-decimal lat/lng rounding).
 * 2. Uses Google Routes API computeRouteMatrix to batch up to 10 contractors in a SINGLE HTTP call.
 * 3. Safe fallback to local Haversine distance if API key is missing or call fails.
 */
@Service
public class GoogleMapsService {

    private static final Logger log = LoggerFactory.getLogger(GoogleMapsService.class);

    private static final String ROUTES_MATRIX_URL = "https://routes.googleapis.com/distanceMatrix/v2:computeRouteMatrix";
    private static final String PLACES_AUTOCOMPLETE_URL = "https://places.googleapis.com/v1/places:autocomplete";
    private static final String PLACES_DETAILS_URL_PREFIX = "https://places.googleapis.com/v1/places/";
    private static final String GEOCODING_URL = "https://maps.googleapis.com/maps/api/geocode/json";
    private static final long CACHE_TTL_MS = 24 * 60 * 60 * 1000L; // 24 hours

    private final SettingsService settings;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Cache key: "originLat_3dec,originLng_3dec->destLat_3dec,destLng_3dec"
    private final Map<String, CachedDistance> distanceCache = new ConcurrentHashMap<>();
    private final Map<String, CachedSuggestions> suggestionCache = new ConcurrentHashMap<>();
    private final Map<String, CachedPlaceDetail> placeDetailCache = new ConcurrentHashMap<>();
    private final Map<String, CachedGeocode> geocodeCache = new ConcurrentHashMap<>();

    @Autowired
    public GoogleMapsService(SettingsService settings) {
        this.settings = settings;

        // Configure RestTemplate with short timeouts to avoid blocking CRM threads
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3500); // 3.5 seconds
        factory.setReadTimeout(5000);    // 5 seconds
        this.restTemplate = new RestTemplate(factory);
    }

    public static class RoadDistanceResult {
        private final double distanceKm;
        private final int durationSeconds;
        private final String durationText;

        public RoadDistanceResult(double distanceKm, int durationSeconds) {
            this.distanceKm = BigDecimal.valueOf(distanceKm).setScale(1, RoundingMode.HALF_UP).doubleValue();
            this.durationSeconds = durationSeconds;
            if (durationSeconds >= 3600) {
                int hours = durationSeconds / 3600;
                int mins = (durationSeconds % 3600) / 60;
                this.durationText = hours + " hr " + (mins > 0 ? mins + " min" : "");
            } else {
                int mins = Math.max(1, durationSeconds / 60);
                this.durationText = mins + " mins";
            }
        }

        public double getDistanceKm() {
            return distanceKm;
        }

        public int getDurationSeconds() {
            return durationSeconds;
        }

        public String getDurationText() {
            return durationText;
        }
    }

    private static class CachedDistance {
        final RoadDistanceResult result;
        final long timestamp;

        CachedDistance(RoadDistanceResult result) {
            this.result = result;
            this.timestamp = System.currentTimeMillis();
        }

        boolean isExpired() {
            return (System.currentTimeMillis() - timestamp) > CACHE_TTL_MS;
        }
    }

    public static class PlaceSuggestion {
        private String placeId;
        private String description;
        private String mainText;
        private String secondaryText;

        public PlaceSuggestion() {}

        public PlaceSuggestion(String placeId, String description, String mainText, String secondaryText) {
            this.placeId = placeId;
            this.description = description;
            this.mainText = mainText;
            this.secondaryText = secondaryText;
        }

        public String getPlaceId() { return placeId; }
        public void setPlaceId(String placeId) { this.placeId = placeId; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getMainText() { return mainText; }
        public void setMainText(String mainText) { this.mainText = mainText; }
        public String getSecondaryText() { return secondaryText; }
        public void setSecondaryText(String secondaryText) { this.secondaryText = secondaryText; }
    }

    public static class PlaceDetail {
        private String placeId;
        private String area;
        private String formattedAddress;
        private Double latitude;
        private Double longitude;
        private String pincode;
        private String district;
        private String state;
        private String city;

        public PlaceDetail() {}

        public String getPlaceId() { return placeId; }
        public void setPlaceId(String placeId) { this.placeId = placeId; }
        public String getArea() { return area; }
        public void setArea(String area) { this.area = area; }
        public String getFormattedAddress() { return formattedAddress; }
        public void setFormattedAddress(String formattedAddress) { this.formattedAddress = formattedAddress; }
        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }
        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
        public String getPincode() { return pincode; }
        public void setPincode(String pincode) { this.pincode = pincode; }
        public String getDistrict() { return district; }
        public void setDistrict(String district) { this.district = district; }
        public String getState() { return state; }
        public void setState(String state) { this.state = state; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
    }

    private static class CachedSuggestions {
        final List<PlaceSuggestion> list;
        final long timestamp;

        CachedSuggestions(List<PlaceSuggestion> list) {
            this.list = list;
            this.timestamp = System.currentTimeMillis();
        }

        boolean isExpired() {
            return (System.currentTimeMillis() - timestamp) > CACHE_TTL_MS;
        }
    }

    private static class CachedPlaceDetail {
        final PlaceDetail detail;
        final long timestamp;

        CachedPlaceDetail(PlaceDetail detail) {
            this.detail = detail;
            this.timestamp = System.currentTimeMillis();
        }

        boolean isExpired() {
            return (System.currentTimeMillis() - timestamp) > CACHE_TTL_MS;
        }
    }

    private static class CachedGeocode {
        final double[] coords;
        final long timestamp;

        CachedGeocode(double[] coords) {
            this.coords = coords;
            this.timestamp = System.currentTimeMillis();
        }

        boolean isExpired() {
            return (System.currentTimeMillis() - timestamp) > CACHE_TTL_MS;
        }
    }

    public static class TargetLocation {
        private final Long id;
        private final double latitude;
        private final double longitude;

        public TargetLocation(Long id, double latitude, double longitude) {
            this.id = id;
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public Long getId() {
            return id;
        }

        public double getLatitude() {
            return latitude;
        }

        public double getLongitude() {
            return longitude;
        }
    }

    /**
     * Retrieves the configured Google Maps API Key from database or fallback default.
     */
    public String getApiKey() {
        return settings.getConfig("google_maps_key", "AIzaSyAMM26dmdmwAyjC0cBBISce6X40aOIIj-I");
    }

    public boolean isRoutesApiEnabled() {
        String enabled = settings.getConfig("routes_api_enabled", "true");
        String key = getApiKey();
        return "true".equalsIgnoreCase(enabled) && key != null && !key.trim().isEmpty();
    }

    /**
     * Compute driving road distances for a lead and up to 10 candidate contractors
     * in ONE single Google Routes API call. Reuses cache where available.
     *
     * @param leadLat Lead latitude
     * @param leadLng Lead longitude
     * @param targets List of contractor coordinates (max 10)
     * @return Map of contractorId -> RoadDistanceResult
     */
    public Map<Long, RoadDistanceResult> computeBatchRoadDistances(
            Double leadLat, Double leadLng, List<TargetLocation> targets) {

        Map<Long, RoadDistanceResult> resultMap = new HashMap<>();
        if (!DistanceCalculator.isValidCoordinate(leadLat, leadLng) || targets == null || targets.isEmpty()) {
            return resultMap;
        }

        if (!isRoutesApiEnabled()) {
            log.debug("[Routes API] Disabled or key missing, skipping road distance calculation.");
            return resultMap;
        }

        String apiKey = getApiKey();
        List<TargetLocation> uncachedTargets = new ArrayList<>();

        // Check in-memory cache first (Zero API cost)
        for (TargetLocation target : targets) {
            if (!DistanceCalculator.isValidCoordinate(target.getLatitude(), target.getLongitude())) {
                continue;
            }
            String cacheKey = buildCacheKey(leadLat, leadLng, target.getLatitude(), target.getLongitude());
            CachedDistance cached = distanceCache.get(cacheKey);
            if (cached != null && !cached.isExpired()) {
                resultMap.put(target.getId(), cached.result);
            } else {
                uncachedTargets.add(target);
            }
        }

        if (uncachedTargets.isEmpty()) {
            log.debug("[Routes API] All {} targets served from memory cache (0 API calls)", targets.size());
            return resultMap;
        }

        // Limit batch to maximum 10 destinations per call to strictly protect ₹500 budget
        int maxBatch = 10;
        try {
            maxBatch = Integer.parseInt(settings.getConfig("routes_max_contractors", "10"));
        } catch (Exception ignored) {}

        List<TargetLocation> batchToCall = uncachedTargets.size() > maxBatch
                ? uncachedTargets.subList(0, maxBatch)
                : uncachedTargets;

        try {
            // Build Routes computeRouteMatrix payload
            Map<String, Object> requestBody = new HashMap<>();

            // 1 Origin
            Map<String, Object> originObj = new HashMap<>();
            Map<String, Object> originWaypoint = new HashMap<>();
            Map<String, Object> originLoc = new HashMap<>();
            Map<String, Object> originLatLng = new HashMap<>();
            originLatLng.put("latitude", leadLat);
            originLatLng.put("longitude", leadLng);
            originLoc.put("latLng", originLatLng);
            originWaypoint.put("location", originLoc);
            originObj.put("waypoint", originWaypoint);
            requestBody.put("origins", Collections.singletonList(originObj));

            // Multiple Destinations
            List<Map<String, Object>> destList = new ArrayList<>();
            for (TargetLocation t : batchToCall) {
                Map<String, Object> destObj = new HashMap<>();
                Map<String, Object> destWaypoint = new HashMap<>();
                Map<String, Object> destLoc = new HashMap<>();
                Map<String, Object> destLatLng = new HashMap<>();
                destLatLng.put("latitude", t.getLatitude());
                destLatLng.put("longitude", t.getLongitude());
                destLoc.put("latLng", destLatLng);
                destWaypoint.put("location", destLoc);
                destObj.put("waypoint", destWaypoint);
                destList.add(destObj);
            }
            requestBody.put("destinations", destList);
            requestBody.put("travelMode", "DRIVE");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Goog-Api-Key", apiKey);
            headers.set("X-Goog-FieldMask", "originIndex,destinationIndex,distanceMeters,duration,status");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            log.info("[Routes API] Calling computeRouteMatrix for lead ({}, {}) with {} contractors",
                    leadLat, leadLng, batchToCall.size());

            ResponseEntity<String> response = restTemplate.postForEntity(ROUTES_MATRIX_URL, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                if (root.isArray()) {
                    for (JsonNode item : root) {
                        int destIdx = item.path("destinationIndex").asInt(-1);
                        if (destIdx >= 0 && destIdx < batchToCall.size()) {
                            TargetLocation target = batchToCall.get(destIdx);
                            if (item.has("distanceMeters")) {
                                double meters = item.get("distanceMeters").asDouble();
                                int seconds = parseDurationSeconds(item.path("duration").asText(""));
                                RoadDistanceResult result = new RoadDistanceResult(meters / 1000.0, seconds);

                                // Put in result map
                                resultMap.put(target.getId(), result);

                                // Cache for 24h
                                String key = buildCacheKey(leadLat, leadLng, target.getLatitude(), target.getLongitude());
                                distanceCache.put(key, new CachedDistance(result));
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("[Routes API] Failed to compute road distance: {} (falling back to Haversine)", e.getMessage());
        }

        return resultMap;
    }

    /**
     * Compute single road distance and duration with caching.
     */
    public RoadDistanceResult getRoadDistance(Double originLat, Double originLng, Double destLat, Double destLng) {
        if (!DistanceCalculator.isValidCoordinate(originLat, originLng)
                || !DistanceCalculator.isValidCoordinate(destLat, destLng)) {
            return null;
        }

        String cacheKey = buildCacheKey(originLat, originLng, destLat, destLng);
        CachedDistance cached = distanceCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.result;
        }

        List<TargetLocation> list = Collections.singletonList(new TargetLocation(1L, destLat, destLng));
        Map<Long, RoadDistanceResult> res = computeBatchRoadDistances(originLat, originLng, list);
        return res.get(1L);
    }

    /**
     * Compute single road distance with caching.
     */
    public Double getRoadDistanceKm(Double originLat, Double originLng, Double destLat, Double destLng) {
        RoadDistanceResult r = getRoadDistance(originLat, originLng, destLat, destLng);
        return r != null ? r.getDistanceKm() : null;
    }

    private String buildCacheKey(double lat1, double lng1, double lat2, double lng2) {
        return String.format(Locale.US, "%.3f,%.3f->%.3f,%.3f", lat1, lng1, lat2, lng2);
    }

    private int parseDurationSeconds(String durationStr) {
        if (durationStr == null || durationStr.isEmpty()) return 0;
        try {
            // Google Routes duration format: e.g. "360s"
            if (durationStr.endsWith("s")) {
                return (int) Double.parseDouble(durationStr.substring(0, durationStr.length() - 1));
            }
            return Integer.parseInt(durationStr);
        } catch (Exception ignored) {
            return 0;
        }
    }

    /**
     * Search place/area suggestions using Google Places API (New) Autocomplete
     * with in-memory caching and fallback to Nominatim.
     */
    public List<PlaceSuggestion> getPlaceSuggestions(String query) {
        if (query == null || query.trim().length() < 2) {
            return Collections.emptyList();
        }
        String cleanQuery = query.trim();
        String cacheKey = cleanQuery.toLowerCase();
        CachedSuggestions cached = suggestionCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.list;
        }

        String apiKey = getApiKey();
        boolean placesEnabled = "true".equalsIgnoreCase(settings.getConfig("google_places_enabled", "true"));

        if (!placesEnabled || apiKey.isEmpty()) {
            return fallbackNominatimSuggestions(cleanQuery);
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Goog-Api-Key", apiKey);

            Map<String, Object> reqBody = new HashMap<>();
            reqBody.put("input", cleanQuery);
            reqBody.put("includedRegionCodes", Collections.singletonList("in"));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(reqBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(PLACES_AUTOCOMPLETE_URL, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode suggestions = root.path("suggestions");
                List<PlaceSuggestion> list = new ArrayList<>();

                if (suggestions.isArray()) {
                    for (JsonNode s : suggestions) {
                        JsonNode pred = s.path("placePrediction");
                        if (!pred.isMissingNode()) {
                            String placeId = pred.path("placeId").asText("");
                            String desc = pred.path("text").path("text").asText("");
                            String mainText = pred.path("structuredFormat").path("mainText").path("text").asText("");
                            String secondaryText = pred.path("structuredFormat").path("secondaryText").path("text").asText("");

                            if (mainText.isEmpty()) mainText = desc;
                            list.add(new PlaceSuggestion(placeId, desc, mainText, secondaryText));
                        }
                    }
                }

                if (!list.isEmpty()) {
                    suggestionCache.put(cacheKey, new CachedSuggestions(list));
                    return list;
                }
            }
        } catch (Exception e) {
            log.warn("[Places API] Autocomplete query '{}' failed: {} (falling back to Nominatim)", cleanQuery, e.getMessage());
        }

        List<PlaceSuggestion> fallback = fallbackNominatimSuggestions(cleanQuery);
        if (!fallback.isEmpty()) {
            suggestionCache.put(cacheKey, new CachedSuggestions(fallback));
        }
        return fallback;
    }

    /**
     * Fetch place details (coordinates, components, address) for a selected placeId.
     */
    public PlaceDetail getPlaceDetail(String placeId) {
        if (placeId == null || placeId.trim().isEmpty()) {
            return null;
        }
        String cleanId = placeId.trim();
        CachedPlaceDetail cached = placeDetailCache.get(cleanId);
        if (cached != null && !cached.isExpired()) {
            return cached.detail;
        }

        if (cleanId.startsWith("osm_")) {
            return null;
        }

        String apiKey = getApiKey();
        if (apiKey.isEmpty()) {
            return null;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Goog-Api-Key", apiKey);
            headers.set("X-Goog-FieldMask", "id,displayName,location,addressComponents,formattedAddress");

            String url = PLACES_DETAILS_URL_PREFIX + cleanId;
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                PlaceDetail detail = new PlaceDetail();
                detail.setPlaceId(cleanId);
                detail.setFormattedAddress(root.path("formattedAddress").asText(""));

                String displayName = root.path("displayName").path("text").asText("");
                detail.setArea(displayName);

                JsonNode loc = root.path("location");
                if (!loc.isMissingNode()) {
                    detail.setLatitude(loc.path("latitude").asDouble());
                    detail.setLongitude(loc.path("longitude").asDouble());
                }

                JsonNode comps = root.path("addressComponents");
                if (comps.isArray()) {
                    String sublocality = null;
                    String locality = null;
                    String adminLevel3 = null;
                    String adminLevel2 = null;
                    String adminLevel1 = null;
                    String postalCode = null;

                    for (JsonNode c : comps) {
                        String longText = c.path("longText").asText("");
                        JsonNode types = c.path("types");
                        if (types.isArray()) {
                            for (JsonNode t : types) {
                                String typeStr = t.asText("");
                                if ("sublocality_level_1".equals(typeStr) || "sublocality".equals(typeStr)) {
                                    if (sublocality == null) sublocality = longText;
                                } else if ("locality".equals(typeStr)) {
                                    if (locality == null) locality = longText;
                                } else if ("administrative_area_level_3".equals(typeStr)) {
                                    if (adminLevel3 == null) adminLevel3 = longText;
                                } else if ("administrative_area_level_2".equals(typeStr)) {
                                    if (adminLevel2 == null) adminLevel2 = longText;
                                } else if ("administrative_area_level_1".equals(typeStr)) {
                                    if (adminLevel1 == null) adminLevel1 = longText;
                                } else if ("postal_code".equals(typeStr)) {
                                    if (postalCode == null) postalCode = longText;
                                }
                            }
                        }
                    }

                    if (sublocality != null && !sublocality.isEmpty()) {
                        detail.setArea(sublocality);
                    }
                    detail.setCity(locality);
                    detail.setDistrict(adminLevel3 != null ? adminLevel3 : (locality != null ? locality : adminLevel2));
                    detail.setState(adminLevel1);
                    detail.setPincode(postalCode);
                }

                // If postal code is missing, do quick reverse geocode to fetch postal code
                if (detail.getPincode() == null && detail.getLatitude() != null && detail.getLongitude() != null) {
                    String pin = reverseGeocodePostalCode(detail.getLatitude(), detail.getLongitude());
                    if (pin != null) {
                        detail.setPincode(pin);
                    }
                }

                placeDetailCache.put(cleanId, new CachedPlaceDetail(detail));
                return detail;
            }
        } catch (Exception e) {
            log.warn("[Places API] Failed to fetch details for place '{}': {}", cleanId, e.getMessage());
        }

        return null;
    }

    /**
     * Reverse geocode coordinates to find postal code via Google Geocoding API.
     */
    public String reverseGeocodePostalCode(double lat, double lng) {
        String apiKey = getApiKey();
        if (apiKey.isEmpty()) return null;

        try {
            String url = GEOCODING_URL + "?latlng=" + lat + "," + lng + "&key=" + apiKey;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode results = root.path("results");
                if (results.isArray()) {
                    for (JsonNode r : results) {
                        JsonNode comps = r.path("address_components");
                        if (comps.isArray()) {
                            for (JsonNode c : comps) {
                                JsonNode types = c.path("types");
                                if (types.isArray()) {
                                    for (JsonNode t : types) {
                                        if ("postal_code".equals(t.asText(""))) {
                                            return c.path("long_name").asText("");
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    /**
     * Reverse geocode coordinates to PlaceDetail (area, pincode, district, state) via Google Geocoding API with caching.
     */
    public PlaceDetail reverseGeocode(double lat, double lng) {
        String cacheKey = String.format(Locale.US, "rev_%.4f,%.4f", lat, lng);
        CachedPlaceDetail cached = placeDetailCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.detail;
        }

        String apiKey = getApiKey();
        if (!apiKey.isEmpty()) {
            try {
                String url = GEOCODING_URL + "?latlng=" + lat + "," + lng + "&key=" + apiKey;
                ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
                if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                    JsonNode root = objectMapper.readTree(response.getBody());
                    JsonNode results = root.path("results");
                    if (results.isArray() && results.size() > 0) {
                        PlaceDetail detail = new PlaceDetail();
                        detail.setLatitude(lat);
                        detail.setLongitude(lng);

                        JsonNode r0 = results.get(0);
                        detail.setFormattedAddress(r0.path("formatted_address").asText(""));

                        JsonNode comps = r0.path("address_components");
                        if (comps.isArray()) {
                            String sublocality = null;
                            String locality = null;
                            String adminLevel3 = null;
                            String adminLevel2 = null;
                            String adminLevel1 = null;
                            String postalCode = null;

                            for (JsonNode c : comps) {
                                String longText = c.path("long_name").asText("");
                                JsonNode types = c.path("types");
                                if (types.isArray()) {
                                    for (JsonNode t : types) {
                                        String typeStr = t.asText("");
                                        if ("sublocality_level_1".equals(typeStr) || "sublocality".equals(typeStr)) {
                                            if (sublocality == null) sublocality = longText;
                                        } else if ("locality".equals(typeStr)) {
                                            if (locality == null) locality = longText;
                                        } else if ("administrative_area_level_3".equals(typeStr)) {
                                            if (adminLevel3 == null) adminLevel3 = longText;
                                        } else if ("administrative_area_level_2".equals(typeStr)) {
                                            if (adminLevel2 == null) adminLevel2 = longText;
                                        } else if ("administrative_area_level_1".equals(typeStr)) {
                                            if (adminLevel1 == null) adminLevel1 = longText;
                                        } else if ("postal_code".equals(typeStr)) {
                                            if (postalCode == null) postalCode = longText;
                                        }
                                    }
                                }
                            }

                            detail.setArea(sublocality != null ? sublocality : locality);
                            detail.setCity(locality);
                            detail.setDistrict(adminLevel3 != null ? adminLevel3 : (locality != null ? locality : adminLevel2));
                            detail.setState(adminLevel1);
                            detail.setPincode(postalCode);
                        }

                        placeDetailCache.put(cacheKey, new CachedPlaceDetail(detail));
                        return detail;
                    }
                }
            } catch (Exception e) {
                log.warn("[Geocoding API] Reverse geocode failed for ({}, {}): {}", lat, lng, e.getMessage());
            }
        }
        return null;
    }

    /**
     * Geocode an address/area string to [lat, lng] using Google Geocoding API with caching.
     */
    public double[] geocode(String query) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }
        String clean = query.trim();
        String cacheKey = clean.toLowerCase();
        CachedGeocode cached = geocodeCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.coords;
        }

        String apiKey = getApiKey();
        if (!apiKey.isEmpty()) {
            try {
                String url = GEOCODING_URL + "?address=" + java.net.URLEncoder.encode(clean, "UTF-8") 
                        + "&components=country:in&key=" + apiKey;
                ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
                if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                    JsonNode root = objectMapper.readTree(response.getBody());
                    if ("OK".equals(root.path("status").asText(""))) {
                        JsonNode results = root.path("results");
                        if (results.isArray() && results.size() > 0) {
                            JsonNode loc = results.get(0).path("geometry").path("location");
                            double lat = loc.path("lat").asDouble();
                            double lng = loc.path("lng").asDouble();
                            double[] coords = new double[]{lat, lng};
                            geocodeCache.put(cacheKey, new CachedGeocode(coords));
                            return coords;
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("[Geocoding API] Failed for query '{}': {}", clean, e.getMessage());
            }
        }

        return null;
    }

    private List<PlaceSuggestion> fallbackNominatimSuggestions(String query) {
        try {
            String url = "https://nominatim.openstreetmap.org/search?format=json&q=" 
                    + java.net.URLEncoder.encode(query, "UTF-8") 
                    + "&addressdetails=1&countrycodes=in&limit=5";
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "AXOG-CRM/1.0");
            headers.set("Accept-Language", "en");
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (resp.getStatusCode() == HttpStatus.OK && resp.getBody() != null) {
                JsonNode arr = objectMapper.readTree(resp.getBody());
                if (arr.isArray()) {
                    List<PlaceSuggestion> list = new ArrayList<>();
                    for (JsonNode item : arr) {
                        String desc = item.path("display_name").asText("");
                        JsonNode addr = item.path("address");
                        String main = addr.path("suburb").asText("");
                        if (main.isEmpty()) main = addr.path("neighbourhood").asText("");
                        if (main.isEmpty()) main = addr.path("locality").asText("");
                        if (main.isEmpty()) main = addr.path("city_district").asText("");
                        if (main.isEmpty()) main = desc;
                        String sec = addr.path("state_district").asText(addr.path("district").asText(addr.path("state").asText("")));
                        String osmId = item.path("osm_id").asText("");
                        list.add(new PlaceSuggestion("osm_" + osmId, desc, main, sec));
                    }
                    return list;
                }
            }
        } catch (Exception e) {
            log.debug("Nominatim fallback failed: {}", e.getMessage());
        }
        return Collections.emptyList();
    }
}
