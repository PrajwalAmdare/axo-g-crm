package com.axog.crm.controller.api;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.dto.response.AuditLogResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.entity.AuditLog;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.Lead;
import com.axog.crm.repository.AuditLogRepository;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/audit-logs")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AuditLogApiController {

    private static final String CONTRACTOR_USER_PREFIX = "contractor_";

    @Autowired
    private AuditLogRepository repo;

    @Autowired
    private EmployeeRepository employeeRepo;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadRepository leadRepo;

    // GET /api/admin/audit-logs
    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(defaultValue = "") String action,
            @RequestParam(defaultValue = "") String entityType,
            @RequestParam(defaultValue = "") String performedBy,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {

        Page<AuditLog> pg = repo.findWithFilters(
                blank(action),
                blank(entityType),
                blank(performedBy),
                from != null ? from.atStartOfDay() : null,
                to != null ? to.atTime(23, 59, 59) : null,
                PageRequest.of(page, size,
                        Sort.by("createdAt").descending()));

        List<AuditLogResponse> enriched = enrichLogs(pg.getContent());
        PagedResponse<AuditLogResponse> paged = PagedResponse.from(
                new org.springframework.data.domain.PageImpl<>(enriched, pg.getPageable(), pg.getTotalElements()));

        return ResponseEntity.ok(ApiResponse.ok("Success", paged));
    }

    // GET /api/admin/audit-logs/stats
    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        List<Object[]> rows = repo.countByAction();
        Map<String, Long> m = new LinkedHashMap<>();
        long total = 0;
        for (Object[] r : rows) {
            long c = ((Number) r[1]).longValue();
            m.put(r[0].toString(), c);
            total += c;
        }
        m.put("total", total);
        return ResponseEntity.ok(ApiResponse.ok("Success", m));
    }

    // GET /api/admin/audit-logs/contractor/{id}
    @GetMapping("/contractor/{id}")
    public ResponseEntity<?> byContractor(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Success",
                enrichLogs(repo.findByContractorId(id))));
    }

    private List<AuditLogResponse> enrichLogs(List<AuditLog> logs) {
        if (logs == null || logs.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> contractorIds = new HashSet<>();
        Set<Long> employeeIds = new HashSet<>();
        Set<Long> leadIds = new HashSet<>();
        boolean hasEmployeeUsernames = false;

        for (AuditLog log : logs) {
            String et = log.getEntityType();
            Long eid = log.getEntityId();
            if (eid != null && et != null) {
                if ("CONTRACTOR".equalsIgnoreCase(et)) {
                    contractorIds.add(eid);
                } else if ("EMPLOYEE".equalsIgnoreCase(et)) {
                    employeeIds.add(eid);
                } else if ("LEAD".equalsIgnoreCase(et)) {
                    leadIds.add(eid);
                }
            }
            String by = log.getPerformedBy();
            Long actorContractorId = parseContractorIdFromActor(by);
            if (actorContractorId != null) {
                contractorIds.add(actorContractorId);
            } else if (by != null && !by.trim().isEmpty() && !"SYSTEM".equalsIgnoreCase(by.trim())) {
                hasEmployeeUsernames = true;
            }
        }

        Map<Long, String> contractorNames = new HashMap<>();
        if (!contractorIds.isEmpty()) {
            for (Contractor c : contractorRepo.findAllById(contractorIds)) {
                if (c.getId() != null && c.getContractorName() != null) {
                    contractorNames.put(c.getId(), c.getContractorName());
                }
            }
        }

        Map<Long, String> employeeNamesById = new HashMap<>();
        Map<String, String> employeeNamesByUsername = new HashMap<>();
        if (!employeeIds.isEmpty() || hasEmployeeUsernames) {
            for (Employee e : employeeRepo.findAll()) {
                if (e.getId() != null && e.getName() != null) {
                    employeeNamesById.put(e.getId(), e.getName());
                }
                if (e.getUsername() != null && e.getName() != null) {
                    employeeNamesByUsername.put(e.getUsername().toLowerCase().trim(), e.getName());
                }
            }
        }

        Map<Long, String> leadNames = new HashMap<>();
        if (!leadIds.isEmpty()) {
            for (Lead l : leadRepo.findAllById(leadIds)) {
                if (l.getId() != null && l.getCustomerName() != null) {
                    leadNames.put(l.getId(), l.getCustomerName());
                }
            }
        }

        return logs.stream().map(log -> {
            AuditLogResponse r = AuditLogResponse.from(log);
            String et = log.getEntityType();
            Long eid = log.getEntityId();

            if (eid != null && et != null) {
                if ("CONTRACTOR".equalsIgnoreCase(et)) {
                    String cname = contractorNames.get(eid);
                    r.setContractorName(cname);
                    r.setEntityName(cname);
                } else if ("EMPLOYEE".equalsIgnoreCase(et)) {
                    String ename = employeeNamesById.get(eid);
                    r.setAdminName(ename);
                    r.setEntityName(ename);
                } else if ("LEAD".equalsIgnoreCase(et)) {
                    r.setEntityName(leadNames.get(eid));
                }
            }

            String by = log.getPerformedBy();
            Long actorContractorId = parseContractorIdFromActor(by);
            if (actorContractorId != null) {
                String actorContractorName = contractorNames.get(actorContractorId);
                r.setPerformedByName(actorContractorName);
                if (r.getContractorName() == null) {
                    r.setContractorName(actorContractorName);
                }
            } else if (by != null && !by.trim().isEmpty()) {
                String actorAdminName = employeeNamesByUsername.get(by.toLowerCase().trim());
                if (actorAdminName != null) {
                    r.setPerformedByName(actorAdminName);
                    if (r.getAdminName() == null) {
                        r.setAdminName(actorAdminName);
                    }
                }
            }

            return r;
        }).collect(Collectors.toList());
    }

    private Long parseContractorIdFromActor(String performedBy) {
        if (performedBy == null) return null;
        String trimmed = performedBy.trim();
        if (!trimmed.startsWith(CONTRACTOR_USER_PREFIX)) return null;
        try {
            return Long.valueOf(trimmed.substring(CONTRACTOR_USER_PREFIX.length()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String blank(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
