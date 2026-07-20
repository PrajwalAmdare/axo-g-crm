package com.axog.crm.controller.api;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/location")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService service;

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
}
