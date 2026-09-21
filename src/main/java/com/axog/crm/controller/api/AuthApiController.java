package com.axog.crm.controller.api;

import com.axog.crm.dto.request.AdminLoginRequest;
import com.axog.crm.dto.request.RefreshRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.dto.response.LoginResponse;
import com.axog.crm.entity.Employee;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.exception.UnauthorizedException;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.security.JwtTokenProvider;
import com.axog.crm.service.TokenBlacklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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

    @Autowired
    private TokenBlacklistService blacklistService;

    // POST /api/auth/admin/login
    @PostMapping("/admin/login")
    public ResponseEntity<ApiResponse<LoginResponse>> adminLogin(
            @Valid @RequestBody AdminLoginRequest request,
            HttpServletResponse response) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            Employee employee = employeeRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee", "username", request.getUsername()));

            String token = tokenProvider.generateToken(
                    employee.getUsername(),
                    employee.getRole().name(),
                    employee.getAssignedDistricts() != null
                            ? employee.getAssignedDistricts()
                            : "");

            String refreshToken = tokenProvider.generateRefreshToken(employee.getUsername());

            // Set Refresh Token in HttpOnly Cookie
            Cookie cookie = new Cookie("refresh_token", refreshToken);
            cookie.setHttpOnly(true);
            cookie.setSecure(false); // Set to true in production with HTTPS
            cookie.setPath("/");
            cookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
            response.addCookie(cookie);

            // In response body, show only the Access token
            LoginResponse loginResponse = new LoginResponse(
                    token,
                    null, // Hidden from body
                    employee.getUsername(),
                    employee.getRole().name(),
                    employee.getName(),
                    employee.getStateList(),
                    employee.getDistrictList());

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
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "username", username));

        LoginResponse info = new LoginResponse(
                null,
                null,
                employee.getUsername(),
                employee.getRole().name(),
                employee.getName(),
                employee.getStateList(),
                employee.getDistrictList());

        return ResponseEntity.ok(ApiResponse.ok("Authenticated", info));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @RequestBody(required = false) RefreshRequest req,
            HttpServletRequest request,
            HttpServletResponse response) {

        String refreshToken = null;

        // Try to get refresh token from Cookie first
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("refresh_token".equals(c.getName())) {
                    refreshToken = c.getValue();
                }
            }
        }

        // Fallback to request body if cookie not found (useful for mobile apps)
        if (refreshToken == null && req != null) {
            refreshToken = req.getRefreshToken();
        }

        if (refreshToken == null || !tokenProvider.validateToken(refreshToken)) {
            throw new UnauthorizedException("Invalid or missing refresh token");
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "username", username));

        String newToken = tokenProvider.generateToken(
                employee.getUsername(),
                employee.getRole().name(),
                employee.getAssignedDistricts() != null
                        ? employee.getAssignedDistricts()
                        : "");

        String newRefreshToken = tokenProvider.generateRefreshToken(employee.getUsername());

        // Update Cookie
        Cookie cookie = new Cookie("refresh_token", newRefreshToken);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(cookie);

        // On refresh, we show both for confirmation
        LoginResponse loginResponse = new LoginResponse(
                newToken,
                newRefreshToken,
                employee.getUsername(),
                employee.getRole().name(),
                employee.getName(),
                employee.getStateList(),
                employee.getDistrictList());

        return ResponseEntity.ok(ApiResponse.ok("Token refreshed", loginResponse));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {

        String token = request.getHeader("Authorization");

        if (token != null && token.startsWith("Bearer ")) {
            blacklistService.blacklistToken(token.substring(7), 86400000);
        }

        // Clear refresh cookie
        Cookie cookie = new Cookie("refresh_token", null);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return ResponseEntity.ok(ApiResponse.ok("Logged out successfully"));
    }
}
