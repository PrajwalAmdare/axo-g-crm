package com.axog.crm.controller.api;

import com.axog.crm.dto.request.AdminLoginRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.dto.response.LoginResponse;
import com.axog.crm.entity.Employee;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private EmployeeRepository employeeRepository;

    // POST /api/auth/admin/login
    @PostMapping("/admin/login")
    public ResponseEntity<ApiResponse<LoginResponse>> adminLogin(
            @Valid @RequestBody AdminLoginRequest request) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            Employee employee = employeeRepository.findByUsername(request.getUsername()).orElseThrow(null);

            String token = tokenProvider.generateToken(
                    employee.getUsername(),
                    employee.getRole().name(),
                    employee.getAssignedDistricts() != null
                            ? employee.getAssignedDistricts()
                            : "");

            LoginResponse loginResponse = new LoginResponse(
                    token,
                    employee.getUsername(),
                    employee.getRole().name(),
                    employee.getName());

            return ResponseEntity.ok(
                    ApiResponse.ok("Login successful", loginResponse));

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Invalid username or password"));
        } catch (DisabledException e) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Account is deactivated"));
        }
    }

    // GET /api/auth/me — verify token and get current user info
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<LoginResponse>> getCurrentUser() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        Employee employee = employeeRepository.findByUsername(username).orElseThrow(null);

        LoginResponse info = new LoginResponse(
                null,
                employee.getUsername(),
                employee.getRole().name(),
                employee.getName());

        return ResponseEntity.ok(ApiResponse.ok("Authenticated", info));
    }
}