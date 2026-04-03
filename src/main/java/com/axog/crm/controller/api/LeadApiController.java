package com.axog.crm.controller.api;

import com.axog.crm.dto.request.LeadCreateRequest;
import com.axog.crm.dto.request.LeadStatusUpdateRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.service.LeadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/admin/leads")
public class LeadApiController {

    @Autowired
    private LeadService leadService;

    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "") String district,
            @RequestParam(defaultValue = "") String stateName,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
                ApiResponse.ok("Success",
                        leadService.getLeads(status, district, stateName, search, page, size)));
    }

    @GetMapping("/counts")
    public ResponseEntity<?> counts() {
        return ResponseEntity.ok(ApiResponse.ok("Success", leadService.getStatusCounts()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Success", leadService.getLeadById(id)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody LeadCreateRequest req) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Lead created", leadService.createLead(req)));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
            @Valid @RequestBody LeadStatusUpdateRequest req) {
        try {
            return ResponseEntity.ok(
                    ApiResponse.ok("Status updated", leadService.updateStatus(id, req)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<?> history(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Success", leadService.getLeadHistory(id)));
    }

    @GetMapping("/{id}/contractors")
    public ResponseEntity<?> matchedContractors(@PathVariable Long id) {
        // Full implementation comes in Smart Matching module
        return ResponseEntity.ok(ApiResponse.ok("Success", java.util.Collections.emptyList()));
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<?> assign(@PathVariable Long id,
            @RequestBody java.util.Map<String, Object> body) {
        // Full implementation comes in Lead Assignment module
        return ResponseEntity.ok(ApiResponse.ok("Assigned", null));
    }
}