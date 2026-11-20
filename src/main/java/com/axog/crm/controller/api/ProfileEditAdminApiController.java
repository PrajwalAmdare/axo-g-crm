package com.axog.crm.controller.api;

import com.axog.crm.dto.request.ProfileEditRejectRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.dto.response.ProfileEditRequestResponse;
import com.axog.crm.dto.response.ProfileHistoryResponse;
import com.axog.crm.service.ProfileEditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = {"/api/admin/profile-edits", "/api/admin/contractors/profile-edits"})
public class ProfileEditAdminApiController {

    private final ProfileEditService profileEditService;

    @Autowired
    public ProfileEditAdminApiController(ProfileEditService profileEditService) {
        this.profileEditService = profileEditService;
    }

    private String currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.getName() != null) ? auth.getName() : "ADMIN";
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String msg, T data) {
        return ResponseEntity.ok(ApiResponse.ok(msg, data));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.ok("Success", data));
    }

    // ───────────────── LIST REQUESTS ─────────────────
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ProfileEditRequestResponse>>> listRequests(
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "contractorId", required = false) Long contractorId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return ok(profileEditService.listRequests(status, contractorId, page, size));
    }

    // ───────────────── GET SINGLE REQUEST ─────────────────
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProfileEditRequestResponse>> getRequest(@PathVariable Long id) {
        return ok(profileEditService.getRequestById(id));
    }

    // ───────────────── APPROVE REQUEST ─────────────────
    @PostMapping(value = {"/{id}/approve"})
    public ResponseEntity<ApiResponse<ProfileEditRequestResponse>> approveRequest(@PathVariable Long id) {
        return ok("Profile edit request approved", profileEditService.approveRequest(id, currentUser()));
    }

    @PutMapping(value = {"/{id}/approve"})
    public ResponseEntity<ApiResponse<ProfileEditRequestResponse>> approveRequestPut(@PathVariable Long id) {
        return approveRequest(id);
    }

    // ───────────────── REJECT REQUEST ─────────────────
    @PostMapping(value = {"/{id}/reject"})
    public ResponseEntity<ApiResponse<ProfileEditRequestResponse>> rejectRequest(
            @PathVariable Long id,
            @RequestBody(required = false) ProfileEditRejectRequest req) {
        String reason = req != null ? req.getReason() : null;
        return ok("Profile edit request rejected", profileEditService.rejectRequest(id, reason, currentUser()));
    }

    @PutMapping(value = {"/{id}/reject"})
    public ResponseEntity<ApiResponse<ProfileEditRequestResponse>> rejectRequestPut(
            @PathVariable Long id,
            @RequestBody(required = false) ProfileEditRejectRequest req) {
        return rejectRequest(id, req);
    }

    // ───────────────── GET PROFILE HISTORY FOR CONTRACTOR ─────────────────
    @GetMapping("/history/{contractorId}")
    public ResponseEntity<ApiResponse<List<ProfileHistoryResponse>>> getHistory(@PathVariable Long contractorId) {
        return ok(profileEditService.getHistoryForContractor(contractorId));
    }
}
