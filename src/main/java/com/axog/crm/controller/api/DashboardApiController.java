package com.axog.crm.controller.api;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.entity.Employee;
import com.axog.crm.enums.Role;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.service.LeadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardApiController {

    @Autowired
    private LeadService leadService;
    @Autowired
    private EmployeeRepository employeeRepo;
    @Autowired
    private com.axog.crm.repository.ContractorRepository contractorRepo;

    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        Employee emp = employeeRepo.findByUsername(username)
                .orElseThrow(() -> new com.axog.crm.exception.ResourceNotFoundException("Employee", "username", username));

        boolean all = emp.getRole() == Role.SUPER_ADMIN
                || "ALL".equalsIgnoreCase(emp.getAssignedDistricts());
        
        List<String> d = emp.getDistrictList();
        if (all || d.isEmpty()) {
            d = Collections.singletonList("__NEVER_MATCH__");
        }

        Map<String, Object> stats = leadService.getDashboardStats(all, d);
        stats.put("totalEmployees", employeeRepo.count());
        stats.put("activeContractors", contractorRepo.countByFilters(
                com.axog.crm.enums.ContractorStatus.ACTIVE,
                com.axog.crm.enums.ContractorStatus.ACTIVE,
                com.axog.crm.enums.ContractorStatus.SUBSCRIPTION_EXPIRED,
                all, d));
        stats.put("pendingRegistrations", contractorRepo.countRegistrations(com.axog.crm.enums.RegistrationStatus.PENDING, all, d));

        return ResponseEntity.ok(ApiResponse.ok("Success", stats));
    }
}
