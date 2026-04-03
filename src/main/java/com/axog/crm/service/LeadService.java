package com.axog.crm.service;

import com.axog.crm.dto.request.LeadCreateRequest;
import com.axog.crm.dto.request.LeadStatusUpdateRequest;
import com.axog.crm.dto.response.LeadResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadStatusHistory;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.enums.Role;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.repository.LeadStatusHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LeadService {

    @Autowired
    private LeadRepository leadRepo;
    @Autowired
    private LeadStatusHistoryRepository historyRepo;
    @Autowired
    private EmployeeRepository employeeRepo;

    // ── current logged-in employee ────────────────────────────────────────
    private Employee currentEmployee() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return employeeRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + username));
    }

    // ── district binding helpers ──────────────────────────────────────────
    private boolean isAllDistricts(Employee emp) {
        return emp.getRole() == Role.SUPER_ADMIN
                || "ALL".equalsIgnoreCase(emp.getAssignedDistricts());
    }

    private List<String> districtList(Employee emp) {
        if (isAllDistricts(emp))
            return Collections.singletonList("__NEVER_MATCH__");
        List<String> list = emp.getDistrictList();
        return list.isEmpty()
                ? Collections.singletonList("__NEVER_MATCH__")
                : list;
    }

    // ─────────────────────────────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────────────────────────────
    @Transactional
    public LeadResponse createLead(LeadCreateRequest req) {
        Employee emp = currentEmployee();

        Lead lead = new Lead();
        lead.setCustomerName(req.getCustomerName());
        lead.setMobile(req.getMobile());
        lead.setAlternativeMobile(req.getAlternativeMobile());
        lead.setAddress(req.getAddress());
        lead.setPincode(req.getPincode());
        lead.setDistrict(req.getDistrict());
        lead.setState(req.getState());
        lead.setConstructionWork(req.getConstructionWork());
        lead.setBudget(req.getBudget());
        lead.setStatus(req.getStatus() != null ? req.getStatus() : LeadStatus.UNASSIGNED);
        lead.setNote(req.getNote());
        lead.setSource(req.getSource() != null ? req.getSource() : "MANUAL");
        lead.setCreatedBy(emp.getUsername());
        lead.setAssignedEmployee(emp);

        if (req.getFollowUpDate() != null && !req.getFollowUpDate().isEmpty()) {
            lead.setFollowUpDate(LocalDate.parse(req.getFollowUpDate()));
        }

        Lead saved = leadRepo.save(lead);

        recordHistory(saved, null, saved.getStatus(), "Lead created", emp.getUsername());

        return LeadResponse.from(saved);
    }

    // ─────────────────────────────────────────────────────────────────────
    // LIST with filters
    // ─────────────────────────────────────────────────────────────────────
    public PagedResponse<LeadResponse> getLeads(
            String status, String district, String stateName,
            String search, int page, int size) {

        Employee emp = currentEmployee();
        boolean all = isAllDistricts(emp);
        List<String> d = districtList(emp);

        LeadStatus statusEnum = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                statusEnum = LeadStatus.valueOf(status.trim());
            } catch (IllegalArgumentException ignored) {
            }
        }

        Page<Lead> leads = leadRepo.findWithFilters(
                statusEnum,
                blankToNull(district),
                blankToNull(stateName),
                blankToNull(search),
                all,
                d,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));

        return PagedResponse.from(leads.map(LeadResponse::from));
    }

    // ─────────────────────────────────────────────────────────────────────
    // GET BY ID
    // ─────────────────────────────────────────────────────────────────────
    public LeadResponse getLeadById(Long id) {
        Lead lead = leadRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Lead not found: " + id));
        return LeadResponse.from(lead);
    }

    // ─────────────────────────────────────────────────────────────────────
    // UPDATE STATUS
    // ─────────────────────────────────────────────────────────────────────
    @Transactional
    public LeadResponse updateStatus(Long id, LeadStatusUpdateRequest req) {
        Employee emp = currentEmployee();
        Lead lead = leadRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Lead not found: " + id));

        LeadStatus oldStatus = lead.getStatus();
        lead.setStatus(req.getStatus());

        if (req.getFollowUpDate() != null && !req.getFollowUpDate().trim().isEmpty()) {
            lead.setFollowUpDate(LocalDate.parse(req.getFollowUpDate()));
        }

        Lead saved = leadRepo.save(lead);
        recordHistory(saved, oldStatus, req.getStatus(),
                req.getNote(), emp.getUsername());

        return LeadResponse.from(saved);
    }

    // ─────────────────────────────────────────────────────────────────────
    // STATUS COUNTS (tab badges)
    // ─────────────────────────────────────────────────────────────────────
    public Map<String, Long> getStatusCounts() {
        Employee emp = currentEmployee();
        boolean all = isAllDistricts(emp);
        List<String> d = districtList(emp);

        List<Object[]> rows = leadRepo.countGroupedByStatus(all, d);
        Map<String, Long> counts = new LinkedHashMap<>();
        long total = 0L;
        for (Object[] row : rows) {
            String key = row[0].toString();
            long count = ((Number) row[1]).longValue();
            counts.put(key, count);
            total += count;
        }
        counts.put("all", total);
        return counts;
    }

    // ─────────────────────────────────────────────────────────────────────
    // HISTORY
    // ─────────────────────────────────────────────────────────────────────
    public List<Map<String, Object>> getLeadHistory(Long leadId) {
        return historyRepo.findByLeadIdOrderByChangedAtDesc(leadId)
                .stream()
                .map(h -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", h.getId());
                    m.put("fromStatus", h.getFromStatus());
                    m.put("toStatus", h.getToStatus());
                    m.put("note", h.getNote());
                    m.put("changedBy", h.getChangedBy());
                    m.put("changedAt", h.getChangedAt());
                    return m;
                })
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────
    // DISTRICTS (for dropdown)
    // ─────────────────────────────────────────────────────────────────────
    public List<String> getDistricts() {
        return leadRepo.findDistinctDistricts();
    }

    // ─────────────────────────────────────────────────────────────────────
    // DASHBOARD STATS
    // ─────────────────────────────────────────────────────────────────────
    public Map<String, Long> getDashboardStats(boolean allDistricts, List<String> districts) {
        Map<String, Long> stats = new LinkedHashMap<>();
        List<Object[]> rows = leadRepo.countGroupedByStatus(allDistricts, districts);
        long total = 0L;
        Map<String, Long> byStatus = new HashMap<>();
        for (Object[] r : rows) {
            long c = ((Number) r[1]).longValue();
            byStatus.put(r[0].toString(), c);
            total += c;
        }
        stats.put("totalLeads", total);
        stats.put("urgentLeads", byStatus.getOrDefault("URGENT", 0L));
        stats.put("unassignedLeads", byStatus.getOrDefault("UNASSIGNED", 0L));
        stats.put("assignedLeads", byStatus.getOrDefault("ASSIGNED", 0L));
        stats.put("todayLeads", leadRepo.countTodayLeads(allDistricts, districts));
        return stats;
    }

    // ── private helpers ───────────────────────────────────────────────────
    private void recordHistory(Lead lead, LeadStatus from, LeadStatus to,
            String note, String by) {
        LeadStatusHistory h = new LeadStatusHistory();
        h.setLead(lead);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setNote(note);
        h.setChangedBy(by);
        historyRepo.save(h);
    }

    private String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}