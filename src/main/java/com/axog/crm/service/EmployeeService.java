package com.axog.crm.service;

import com.axog.crm.dto.request.AssignDistrictsRequest;
import com.axog.crm.dto.request.EmployeeCreateRequest;
import com.axog.crm.dto.request.EmployeeUpdateRequest;
import com.axog.crm.dto.response.EmployeeResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.entity.Employee;
import com.axog.crm.enums.Role;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import java.util.Map;
import java.util.LinkedHashMap;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository repo;
    @Autowired
    private PasswordEncoder encoder;


    private String currentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // ─────────────────────────────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────────────────────────────
    @Transactional
    public EmployeeResponse create(EmployeeCreateRequest req) {
        if (repo.existsByUsername(req.getUsername()))
            throw new BadRequestException("Username '" + req.getUsername() + "' already taken");
        if (repo.existsByMobile(req.getMobile()))
            throw new BadRequestException("Mobile '" + req.getMobile() + "' already registered");

        Employee emp = new Employee();
        emp.setName(req.getName());
        emp.setUsername(req.getUsername().toLowerCase().trim());
        emp.setPassword(encoder.encode(req.getPassword()));
        emp.setMobile(req.getMobile());
        emp.setEmail(req.getEmail());
        emp.setRole(req.getRole() != null ? req.getRole() : Role.ADMIN);
        emp.setAssignedDistricts(
                normaliseDistricts(req.getAssignedDistricts(), emp.getRole()));
        emp.setAssignedStates(
                normalise(req.getAssignedStates(), emp.getRole()));
        emp.setIsActive(true);
        emp.setCreatedBy(currentUsername());

        Employee saved = repo.save(emp);
        return convertToResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────
    // LIST
    // ─────────────────────────────────────────────────────────────────────
    public PagedResponse<EmployeeResponse> list(
            String search, String role, Boolean isActive, int page, int size) {

        Role roleEnum = null;
        if (role != null && !role.trim().isEmpty()) {
            try {
                roleEnum = Role.valueOf(role.trim());
            } catch (IllegalArgumentException ignored) {
            }
        }

        Page<Employee> pg = repo.findWithFilters(
                blankToNull(search), roleEnum, isActive,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));

        return PagedResponse.from(pg.map(this::convertToResponse));
    }

    // ─────────────────────────────────────────────────────────────────────
    // GET BY ID
    // ─────────────────────────────────────────────────────────────────────
    public EmployeeResponse getById(Long id) {
        return convertToResponse(findOrThrow(id));
    }

    // ─────────────────────────────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────────────────────────────
    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest req) {
        Employee emp = findOrThrow(id);

        if (req.getName() != null && !req.getName().trim().isEmpty())
            emp.setName(req.getName().trim());
        if (req.getMobile() != null && !req.getMobile().trim().isEmpty()) {
            if (!req.getMobile().equals(emp.getMobile())
                    && repo.existsByMobile(req.getMobile()))
                throw new BadRequestException("Mobile already registered");
            emp.setMobile(req.getMobile());
        }
        if (req.getEmail() != null)
            emp.setEmail(req.getEmail().trim());
        if (req.getRole() != null)
            emp.setRole(req.getRole());
        if (req.getAssignedDistricts() != null)
            emp.setAssignedDistricts(normaliseDistricts(req.getAssignedDistricts(), emp.getRole()));
        if (req.getAssignedStates() != null)
            emp.setAssignedStates(normalise(req.getAssignedStates(), emp.getRole()));
        if (req.getNewPassword() != null && !req.getNewPassword().trim().isEmpty())
            emp.setPassword(encoder.encode(req.getNewPassword()));

        Employee saved = repo.save(emp);
        return convertToResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────
    // ASSIGN DISTRICTS
    // ─────────────────────────────────────────────────────────────────────
    @Transactional
    public EmployeeResponse assignDistricts(Long id, AssignDistrictsRequest req) {
        Employee emp = findOrThrow(id);

        if (req.getDistricts() != null)
            emp.setAssignedDistricts(
                    req.getDistricts().isEmpty() ? null
                            : normaliseDistricts(String.join(",", req.getDistricts()), emp.getRole()));
        if (req.getStates() != null)
            emp.setAssignedStates(
                    req.getStates().isEmpty() ? null
                            : String.join(",", req.getStates()));

        return convertToResponse(repo.save(emp));
    }

    // ─────────────────────────────────────────────────────────────────────
    // TOGGLE ACTIVE
    // ─────────────────────────────────────────────────────────────────────
    @Transactional
    public EmployeeResponse toggleActive(Long id) {
        Employee emp = findOrThrow(id);
        emp.setIsActive(!emp.getIsActive());
        return convertToResponse(repo.save(emp));
    }

    // ─────────────────────────────────────────────────────────────────────
    // STATS (for dashboard)
    // ─────────────────────────────────────────────────────────────────────
    public Map<String, Long> getStats() {
        Map<String, Long> m = new LinkedHashMap<>();
        m.put("total", repo.count());
        m.put("active", repo.countByIsActive(true));
        m.put("inactive", repo.countByIsActive(false));
        m.put("admins", repo.countByRole(Role.ADMIN));
        m.put("super_admins", repo.countByRole(Role.SUPER_ADMIN));
        return m;
    }

    // ── helpers ───────────────────────────────────────────────────────────
    private Employee findOrThrow(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
    }

    private String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private String normaliseDistricts(String raw, Role role) {
        if (role == Role.SUPER_ADMIN)
            return "ALL";
        if (raw == null || raw.trim().isEmpty())
            return null;
        String normalized = com.axog.crm.util.AddressSanitizer.normalizeDistrictsList(raw);
        return (normalized == null || normalized.trim().isEmpty()) ? null : normalized.trim();
    }

    private String normalise(String raw, Role role) {
        if (role == Role.SUPER_ADMIN)
            return "ALL";
        if (raw == null || raw.trim().isEmpty())
            return null;
        // clean each entry, remove blanks, re-join
        String[] parts = raw.split(",");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) {
                if (sb.length() > 0)
                    sb.append(",");
                sb.append(t);
            }
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    private EmployeeResponse convertToResponse(Employee emp) {
        return EmployeeResponse.from(emp);
    }
}
