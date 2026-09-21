package com.axog.crm.security;

import com.axog.crm.entity.Employee;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.service.SettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private SettingsService settingsService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Employee not found: " + username));

        if (!employee.getIsActive()) {
            throw new UsernameNotFoundException("Account is deactivated");
        }

        // IP restriction check (Bypass for SUPER_ADMIN)
        if (!employee.isSuperAdmin()) {
            String ipWhitelistRaw = settingsService.getConfig("admin_ip_whitelist", "");
            if (ipWhitelistRaw != null && !ipWhitelistRaw.trim().isEmpty()) {
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = attributes.getRequest();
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
                        throw new UsernameNotFoundException("Login restricted from this IP address");
                    }
                }
            }
        }

        return User.builder()
                .username(employee.getUsername())
                .password(employee.getPassword())
                .authorities(Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + employee.getRole().name())))
                .build();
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
}
