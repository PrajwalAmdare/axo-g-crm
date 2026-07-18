package com.axog.crm.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.axog.crm.service.SettingsService;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

@Component
public class AdminIpWhitelistFilter extends OncePerRequestFilter {

    @Autowired
    private SettingsService settingsService;

    @Autowired
    private JwtTokenProvider tokenProvider;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        
        // Remove context path if present
        if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        // Check if the path is an admin path or admin login
        boolean isAdminPath = path.startsWith("/admin/") || 
                              path.startsWith("/api/admin/") || 
                              path.equals("/admin") ||
                              path.equals("/api/admin") ||
                              path.equals("/api/auth/admin/login");

        boolean isLoginPath = path.equals("/admin/login") || 
                              path.equals("/admin/login-process") || 
                              path.equals("/api/auth/admin/login");

        if (isAdminPath && !isLoginPath) {
            boolean isSuperAdmin = false;

            // 1. Check from JWT token (API requests)
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                try {
                    if (tokenProvider.validateToken(token)) {
                        String role = tokenProvider.getRoleFromToken(token);
                        if ("SUPER_ADMIN".equalsIgnoreCase(role)) {
                            isSuperAdmin = true;
                        }
                    }
                } catch (Exception e) {
                    // Ignore, validation failure will be handled by security filters
                }
            }

            // 2. Check from Session (Web requests)
            if (!isSuperAdmin) {
                javax.servlet.http.HttpSession session = request.getSession(false);
                if (session != null) {
                    Object contextObj = session.getAttribute("SPRING_SECURITY_CONTEXT");
                    if (contextObj instanceof org.springframework.security.core.context.SecurityContext) {
                        org.springframework.security.core.context.SecurityContext secCtx = 
                                (org.springframework.security.core.context.SecurityContext) contextObj;
                        if (secCtx.getAuthentication() != null && secCtx.getAuthentication().isAuthenticated()) {
                            isSuperAdmin = secCtx.getAuthentication().getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
                        }
                    }
                }
            }

            if (!isSuperAdmin) {
                String ipWhitelistRaw = settingsService.getConfig("admin_ip_whitelist", "");
                if (ipWhitelistRaw != null && !ipWhitelistRaw.trim().isEmpty()) {
                    String clientIp = getClientIp(request);
                    List<String> whitelist = Arrays.asList(ipWhitelistRaw.split(","));
                    boolean isAllowed = false;
                    for (String allowedIp : whitelist) {
                        if (allowedIp.trim().equals(clientIp)) {
                            isAllowed = true;
                            break;
                        }
                    }

                    if (!isAllowed) {
                        logger.warn("Blocked admin access attempt from unauthorized IP: " + clientIp + " to path: " + path);
                        if (path.startsWith("/api/")) {
                            sendError(response, HttpServletResponse.SC_FORBIDDEN, "Access denied from this IP address");
                        } else {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied from this IP address");
                        }
                        return;
                    }
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("error", message);
        body.put("timestamp", java.time.LocalDateTime.now().toString());

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
