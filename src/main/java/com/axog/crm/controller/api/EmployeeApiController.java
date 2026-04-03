package com.axog.crm.controller.api;

import com.axog.crm.dto.request.AssignDistrictsRequest;
import com.axog.crm.dto.request.EmployeeCreateRequest;
import com.axog.crm.dto.request.EmployeeUpdateRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/admin/employees")
public class EmployeeApiController {

    @Autowired
    private EmployeeService svc;

    // GET /api/admin/employees
    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String role,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ok(svc.list(search, role, isActive, page, size));
    }

    // GET /api/admin/employees/stats
    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        return ok(svc.getStats());
    }

    // GET /api/admin/employees/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable Long id) {
        try {
            return ok(svc.getById(id));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 404);
        }
    }

    // POST /api/admin/employees
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> create(@Valid @RequestBody EmployeeCreateRequest req) {
        try {
            return ok("Employee created", svc.create(req));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // PUT /api/admin/employees/{id}
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> update(@PathVariable Long id,
            @RequestBody EmployeeUpdateRequest req) {
        try {
            return ok("Updated", svc.update(id, req));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // PUT /api/admin/employees/{id}/districts
    @PutMapping("/{id}/districts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<?> assignDistricts(@PathVariable Long id,
            @RequestBody AssignDistrictsRequest req) {
        try {
            return ok("Districts assigned", svc.assignDistricts(id, req));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // PUT /api/admin/employees/{id}/toggle
    @PutMapping("/{id}/toggle")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> toggle(@PathVariable Long id) {
        try {
            return ok("Status toggled", svc.toggleActive(id));
        } catch (RuntimeException e) {
            return err(e.getMessage(), 400);
        }
    }

    // ── helpers ───────────────────────────────────────────────────────────
    private <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.ok("Success", data));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String msg, T data) {
        return ResponseEntity.ok(ApiResponse.ok(msg, data));
    }

    private <T> ResponseEntity<ApiResponse<T>> err(String msg, int status) {
        return ResponseEntity.status(status).body(ApiResponse.error(msg));
    }
}