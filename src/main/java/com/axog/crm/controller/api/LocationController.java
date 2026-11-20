package com.axog.crm.controller.api;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.service.GoogleMapsService;
import com.axog.crm.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/location")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService service;
    private final GoogleMapsService googleMapsService;

    // ✅ Get all states
    @GetMapping("/states")
    public ResponseEntity<ApiResponse<?>> getStates() {
        return ResponseEntity.ok(
                ApiResponse.ok("States fetched", service.getAllStates())
        );
    }

    // ✅ Get districts by stateId
    @GetMapping("/districts/{stateId}")
    public ResponseEntity<ApiResponse<?>> getDistricts(@PathVariable Long stateId) {
        return ResponseEntity.ok(
                ApiResponse.ok("Districts fetched",
                        service.getDistrictsByState(stateId))
        );
    }

    // ✅ Google Places Autocomplete for Area Suggestions
    @GetMapping("/places/autocomplete")
    public ResponseEntity<ApiResponse<List<GoogleMapsService.PlaceSuggestion>>> autocomplete(
            @RequestParam(value = "q", defaultValue = "") String query) {
        return ResponseEntity.ok(
                ApiResponse.ok("Suggestions fetched", googleMapsService.getPlaceSuggestions(query))
        );
    }

    // ✅ Google Places Details (coords, pincode, district, state)
    @GetMapping("/places/details")
    public ResponseEntity<ApiResponse<GoogleMapsService.PlaceDetail>> placeDetails(
            @RequestParam("placeId") String placeId) {
        return ResponseEntity.ok(
                ApiResponse.ok("Place details fetched", googleMapsService.getPlaceDetail(placeId))
        );
    }

    // ✅ Google Reverse Geocode (from map click/pin)
    @GetMapping("/places/reverse-geocode")
    public ResponseEntity<ApiResponse<GoogleMapsService.PlaceDetail>> reverseGeocode(
            @RequestParam("lat") double lat,
            @RequestParam("lng") double lng) {
        return ResponseEntity.ok(
                ApiResponse.ok("Reverse geocode fetched", googleMapsService.reverseGeocode(lat, lng))
        );
    }

    // ✅ Calculate Distance (Google Routes road distance & duration + straight-line Haversine)
    @GetMapping("/distance")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getDistance(
            @RequestParam("lat1") Double lat1,
            @RequestParam("lng1") Double lng1,
            @RequestParam("lat2") Double lat2,
            @RequestParam("lng2") Double lng2) {

        Double straightKm = com.axog.crm.util.DistanceCalculator.calculateDistanceKm(lat1, lng1, lat2, lng2);
        Double roadKm = null;
        String duration = null;

        if (googleMapsService != null && googleMapsService.isRoutesApiEnabled()) {
            GoogleMapsService.RoadDistanceResult rr = googleMapsService.getRoadDistance(lat1, lng1, lat2, lng2);
            if (rr != null) {
                roadKm = rr.getDistanceKm();
                duration = rr.getDurationText();
            }
        }

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("straightLineKm", straightKm);
        result.put("roadDistanceKm", roadKm != null ? roadKm : straightKm);
        result.put("isRoadDistance", roadKm != null);
        result.put("duration", duration);

        return ResponseEntity.ok(ApiResponse.ok("Distance calculated", result));
    }
}
