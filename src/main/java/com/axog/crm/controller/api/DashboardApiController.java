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

    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        Employee emp = employeeRepo.findByUsername(username).orElseThrow(null);
        boolean all = emp.getRole() == Role.SUPER_ADMIN
                || "ALL".equalsIgnoreCase(emp.getAssignedDistricts());
        List<String> d = all
                ? Collections.singletonList("__NEVER_MATCH__")
                : emp.getDistrictList();

        Map<String, Long> stats = leadService.getDashboardStats(all, d);
        stats.put("totalEmployees", employeeRepo.count());
        stats.put("activeContractors", 0L); // wired when Contractor module is done

        return ResponseEntity.ok(ApiResponse.ok("Success", stats));
    }
}