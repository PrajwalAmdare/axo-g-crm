package com.axog.crm.controller.api;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.entity.Employee;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.service.SettingsService;
import com.axog.crm.service.EmployeePerformanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsApiController {

    private final SettingsService settingsService;
    private final EmployeeRepository employeeRepo;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private EmployeePerformanceService performanceService;

    public SettingsApiController(SettingsService settingsService,
            EmployeeRepository employeeRepo,
            PasswordEncoder passwordEncoder) {
        this.settingsService = settingsService;
        this.employeeRepo = employeeRepo;
        this.passwordEncoder = passwordEncoder;
    }

    private String currentUser() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // ── SYSTEM SETTINGS ───────────────────────────────────────────────────

    @GetMapping("/system")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> getSystemConfigs() {
        return ResponseEntity.ok(ApiResponse.ok("System configurations retrieved", settingsService.getAllConfigs()));
    }

    @PostMapping("/system")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateSystemConfigs(@RequestBody Map<String, String> configs) {
        settingsService.updateConfigs(configs);
        return ResponseEntity.ok(ApiResponse.ok("System configurations updated", null));
    }

    // ── PROFILE SETTINGS ──────────────────────────────────────────────────

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Employee>> getMyProfile() {
        Employee emp = employeeRepo.findByUsername(currentUser())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "username", currentUser()));
        // Mask password
        emp.setPassword(null);
        return ResponseEntity.ok(ApiResponse.ok("Profile retrieved", emp));
    }

    @PostMapping("/profile")
    public ResponseEntity<ApiResponse<Void>> updateProfile(@RequestBody Map<String, String> data) {
        Employee emp = employeeRepo.findByUsername(currentUser())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "username", currentUser()));

        if (data.containsKey("name"))
            emp.setName(data.get("name"));
        if (data.containsKey("email"))
            emp.setEmail(data.get("email"));
        if (data.containsKey("mobile"))
            emp.setMobile(data.get("mobile"));

        if (data.containsKey("newPassword") && !data.get("newPassword").isEmpty()) {
            if (!data.containsKey("currentPassword")) {
                throw new BadRequestException("Current password is required to change password");
            }
            if (!passwordEncoder.matches(data.get("currentPassword"), emp.getPassword())) {
                throw new BadRequestException("Current password does not match");
            }
            emp.setPassword(passwordEncoder.encode(data.get("newPassword")));
        }

        employeeRepo.save(emp);
        return ResponseEntity.ok(ApiResponse.ok("Profile updated successfully", null));
    }

    @GetMapping("/profile/performance")
    public ResponseEntity<?> getMyPerformance(
            @RequestParam(defaultValue = "month") String range,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        // Fetch stats for all employees using our existing performance service
        java.util.List<com.axog.crm.dto.response.EmployeePerformanceResponse> list = 
                performanceService.getPerformance(range, startDate, endDate);
                
        // Filter to find the stats for the currently authenticated user
        String currentUsername = currentUser().toLowerCase().trim();
        com.axog.crm.dto.response.EmployeePerformanceResponse myPerf = list.stream()
                .filter(e -> e.getUsername() != null && e.getUsername().toLowerCase().trim().equals(currentUsername))
                .findFirst()
                .orElse(null);
                
        if (myPerf == null) {
            // Return empty/zero performance response if not found
            myPerf = new com.axog.crm.dto.response.EmployeePerformanceResponse();
            myPerf.setName(currentUser());
            myPerf.setUsername(currentUser());
            myPerf.setRole("EMPLOYEE");
        }
        
        return ResponseEntity.ok(ApiResponse.ok("My performance metrics retrieved", myPerf));
    }

    @GetMapping("/profile/performance/standing-helper")
    public ResponseEntity<?> getPerformanceStandingHelper(
            @RequestParam(defaultValue = "month") String range,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        // Fetch performance summary list
        java.util.List<com.axog.crm.dto.response.EmployeePerformanceResponse> list = 
                performanceService.getPerformance(range, startDate, endDate);
        
        java.util.List<java.util.Map<String, Object>> cleanList = list.stream().map(e -> {
            java.util.Map<String, Object> m = new java.util.HashMap<>();
            m.put("username", e.getUsername());
            m.put("totalActions", e.getTotalActions());
            return m;
        }).collect(java.util.stream.Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.ok("Team standing data retrieved", cleanList));
    }
}
