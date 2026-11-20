package com.axog.crm.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class GeocodingService {

    private static final Logger log = LoggerFactory.getLogger(GeocodingService.class);
    private final ObjectMapper objectMapper;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private GoogleMapsService googleMapsService;

    public GeocodingService() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Geocodes an address or pincode to latitude and longitude using Google Geocoding API with Nominatim fallback.
     * @param query The address, pincode, or district to search for.
     * @return double[] {latitude, longitude} or null if not found.
     */
    public double[] geocode(String query) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }

        // Try Google Geocoding API first
        if (googleMapsService != null) {
            double[] coords = googleMapsService.geocode(query);
            if (coords != null) {
                return coords;
            }
        }

        HttpURLConnection conn = null;
        try {
            String encodedQuery = URLEncoder.encode(query, "UTF-8");
            String urlString = "https://nominatim.openstreetmap.org/search?q=" + encodedQuery + "&format=json&limit=1";
            URL url = new URL(urlString);

            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "AXOG-CRM/1.0 (contact: support@axog.com)");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int status = conn.getResponseCode();
            if (status == 200) {
                try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    
                    JsonNode root = objectMapper.readTree(response.toString());
                    if (root.isArray() && root.size() > 0) {
                        JsonNode result = root.get(0);
                        double lat = result.get("lat").asDouble();
                        double lon = result.get("lon").asDouble();
                        return new double[]{lat, lon};
                    }
                }
            } else {
                log.warn("Geocoding failed for query '{}': HTTP status {}", query, status);
            }
        } catch (Exception e) {
            log.error("Error during geocoding for query '{}': {}", query, e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return null;
    }

    /**
     * Search address suggestions using Nominatim (OSM).
     * @param query The query to search for.
     * @return JsonNode containing the search results or null if failed.
     */
    public JsonNode searchSuggestions(String query) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }

        HttpURLConnection conn = null;
        try {
            String encodedQuery = URLEncoder.encode(query, "UTF-8");
            String urlString = "https://nominatim.openstreetmap.org/search?q=" + encodedQuery + "&format=json&addressdetails=1&countrycodes=in&limit=5";
            URL url = new URL(urlString);

            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "AXOG-CRM/1.0 (contact: support@axog.com)");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int status = conn.getResponseCode();
            if (status == 200) {
                try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    return objectMapper.readTree(response.toString());
                }
            } else {
                log.warn("Suggestions failed for query '{}': HTTP status {}", query, status);
            }
        } catch (Exception e) {
            log.error("Error during suggestions search for query '{}': {}", query, e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        return null;
    }
}
