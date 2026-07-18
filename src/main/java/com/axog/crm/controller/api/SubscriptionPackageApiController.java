package com.axog.crm.controller.api;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.entity.SubscriptionPackage;
import com.axog.crm.repository.SubscriptionPackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@RestController
@RequestMapping("/api/admin/packages")
public class SubscriptionPackageApiController {

    @Autowired
    private SubscriptionPackageRepository repo;
    
    @Autowired
    private com.axog.crm.repository.EmployeeRepository employeeRepo;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<?>> list(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district) {
        
        // If state and district are provided, filter for a specific contractor
        if (state != null && !state.isEmpty() && district != null && !district.isEmpty()) {
            List<SubscriptionPackage> pkgs = repo.findPackagesByLocation(state, district);
            return ResponseEntity.ok(ApiResponse.ok("Fetched for location", pkgs));
        }

        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        com.axog.crm.entity.Employee emp = employeeRepo.findByUsername(username).orElse(null);

        if (emp != null && emp.getRole() == com.axog.crm.enums.Role.SUPER_ADMIN) {
            return ResponseEntity.ok(ApiResponse.ok("Fetched", repo.findAll()));
        }

        List<String> dList = new java.util.ArrayList<>();
        List<String> sList = new java.util.ArrayList<>();
        if (emp != null) {
            dList.addAll(emp.getDistrictList());
            sList.addAll(emp.getStateList());
        }

        if (sList.contains("ALL") && dList.contains("ALL")) {
            return ResponseEntity.ok(ApiResponse.ok("Fetched", repo.findAll()));
        } else if (dList.contains("ALL")) {
            return ResponseEntity.ok(ApiResponse.ok("Fetched", repo.findByStateIn(sList)));
        } else if (sList.contains("ALL")) {
            return ResponseEntity.ok(ApiResponse.ok("Fetched", repo.findByDistrictIn(dList)));
        } else {
            return ResponseEntity.ok(ApiResponse.ok("Fetched", repo.findByStateInAndDistrictIn(sList, dList)));
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<?>> create(@RequestBody SubscriptionPackage p) {
        validateAccess(p);
        return ResponseEntity.ok(ApiResponse.ok("Created", repo.save(p)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<?>> update(@PathVariable Long id, @RequestBody SubscriptionPackage p) {
        validateAccess(p);
        p.setId(id);
        return ResponseEntity.ok(ApiResponse.ok("Updated", repo.save(p)));
    }

    private void validateAccess(SubscriptionPackage p) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        com.axog.crm.entity.Employee emp = employeeRepo.findByUsername(username).orElseThrow(() -> new RuntimeException("Unauthorized"));
        
        if (emp.getRole() == com.axog.crm.enums.Role.SUPER_ADMIN) return;
        
        if (!emp.getStateList().contains(p.getState()) && !"ALL".equals(p.getState())) {
            throw new RuntimeException("Access Denied: Cannot manage packages for this state");
        }
        if (!emp.getDistrictList().contains(p.getDistrict()) && !"ALL".equals(p.getDistrict())) {
            throw new RuntimeException("Access Denied: Cannot manage packages for this district");
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {
        SubscriptionPackage p = repo.findById(id).orElseThrow(() -> new RuntimeException("Package not found"));
        validateAccess(p);
        try {
            repo.delete(p);
            repo.flush();
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new com.axog.crm.exception.BadRequestException("Cannot delete this package because it is referenced by existing contractor subscriptions, active accounts, or payment records. Please deactivate it instead.");
        }
        return ResponseEntity.ok(ApiResponse.ok("Deleted", null));
    }
}
