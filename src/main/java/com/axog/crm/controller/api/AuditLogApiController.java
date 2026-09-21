package com.axog.crm.controller.api;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.entity.AuditLog;
import com.axog.crm.repository.AuditLogRepository;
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

@RestController
@RequestMapping("/api/admin/audit-logs")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AuditLogApiController {

    @Autowired
    private AuditLogRepository repo;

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

        return ResponseEntity.ok(ApiResponse.ok("Success",
                PagedResponse.from(pg)));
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
                repo.findByContractorId(id)));
    }

    private String blank(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
