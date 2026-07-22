package com.axog.crm.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.axog.crm.service.TokenBlacklistService;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private TokenBlacklistService blacklistService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getServletPath();

        // ✅ Skip admin UI
        if (path.startsWith("/admin")) {
            filterChain.doFilter(request, response);
            return;
        }

        // ✅ Skip token validation for refresh endpoints so expired access tokens don't block the request
        if (path.equals("/api/auth/refresh") || path.equals("/api/auth/contractor/refresh")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = extractToken(request);

        if (StringUtils.hasText(token)) {
            try {

                // 🔥 Blacklist check
                if (blacklistService.isBlacklisted(token)) {
                    throw new Exception("Token has been revoked");
                }

                if (tokenProvider.validateToken(token)) {

                    String username = tokenProvider.getUsernameFromToken(token);
                    String role = tokenProvider.getRoleFromToken(token);

                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            Collections.singletonList(
                                    new SimpleGrantedAuthority("ROLE_" + role)));

                    SecurityContextHolder.getContext().setAuthentication(auth);
                }

            } catch (Exception e) {
                SecurityContextHolder.clearContext();
                // Only send error JSON for protected API requests, skip for public endpoints so they can be accessed anonymously even with expired token
                if (isProtectedApi(request)) {
                    sendError(response, HttpServletResponse.SC_UNAUTHORIZED,
                            e.getMessage());
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String bearer = request.getHeader("Authorization");

        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }

        if (request.getSession(false) != null) {
            Object token = request.getSession().getAttribute("JWT_TOKEN");
            if (token != null)
                return token.toString();
        }

        return null;
    }

    private boolean isProtectedApi(HttpServletRequest request) {
        String path = request.getServletPath();
        
        // Not an API path
        if (!path.startsWith("/api/")) {
            return false;
        }
        
        // Public endpoints that match ApiSecurityConfig permitAll()
        if (path.startsWith("/api/public/") || 
            path.startsWith("/api/auth/") || 
            path.startsWith("/api/webhook/") || 
            path.startsWith("/api/location/")) {
            return false;
        }
        
        // POST /api/admin/contractors is permitted
        if (path.equals("/api/admin/contractors") && "POST".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        
        return true;
    }

    /**
     * Send JSON error response matching ApiResponse format
     */
    private void sendError(HttpServletResponse response, int status,
                           String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("error", message);
        body.put("timestamp", java.time.LocalDateTime.now().toString());

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
