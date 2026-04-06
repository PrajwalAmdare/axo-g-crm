package com.axog.crm.controller.api;

import com.axog.crm.dto.request.*;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.service.ContractorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/admin/contractors")
public class ContractorApiController {

    @Autowired
    private ContractorService svc;

    // GET /api/admin/contractors
    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String district,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ok(svc.list(search, district, status, page, size));
    }

    // GET /api/admin/contractors/stats
    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        return ok(svc.getStats());
    }

    // GET /api/admin/contractors/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable Long id) {
        try {
            return ok(svc.getById(id));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 404);
        }
    }

    // POST /api/admin/contractors
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> create(@Valid @RequestBody ContractorCreateRequest req) {
        try {
            return ok("Contractor registered", svc.create(req));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // PUT /api/admin/contractors/{id}
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> update(@PathVariable Long id,
            @RequestBody ContractorCreateRequest req) {
        try {
            return ok("Updated", svc.update(id, req));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // PUT /api/admin/contractors/{id}/grade
    @PutMapping("/{id}/grade")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> updateGrade(@PathVariable Long id,
            @Valid @RequestBody GradeUpdateRequest req) {
        try {
            return ok("Grade updated", svc.updateGrade(id, req));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // PUT /api/admin/contractors/{id}/block
    @PutMapping("/{id}/block")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> block(@PathVariable Long id,
            @Valid @RequestBody BlockRequest req) {
        try {
            return ok("Contractor blocked", svc.block(id, req));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // PUT /api/admin/contractors/{id}/unblock
    @PutMapping("/{id}/unblock")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> unblock(@PathVariable Long id) {
        try {
            return ok("Contractor unblocked", svc.unblock(id));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // PUT /api/admin/contractors/{id}/subscription
    @PutMapping("/{id}/subscription")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> activateSub(@PathVariable Long id,
            @Valid @RequestBody SubscriptionRequest req) {
        try {
            return ok("Subscription activated", svc.activateSubscription(id, req));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // PUT /api/admin/contractors/{id}/membership
    @PutMapping("/{id}/membership")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> grantMembership(@PathVariable Long id) {
        try {
            return ok("5-year membership granted", svc.grantFreeYearMembership(id));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // GET /api/admin/contractors/{id}/subscriptions
    @GetMapping("/{id}/subscriptions")
    public ResponseEntity<?> subHistory(@PathVariable Long id) {
        return ok(svc.getSubscriptionHistory(id));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.ok("Success", data));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String msg, T data) {
        return ResponseEntity.ok(ApiResponse.ok(msg, data));
    }

    private <T> ResponseEntity<ApiResponse<T>> err(String msg, int code) {
        return ResponseEntity.status(code).body(ApiResponse.error(msg));
    }
}