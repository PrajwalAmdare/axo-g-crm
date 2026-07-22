package com.axog.crm.service;

import com.axog.crm.dto.request.LeadCreateRequest;
import com.axog.crm.dto.request.LeadStatusUpdateRequest;
import com.axog.crm.dto.response.LeadResponse;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.LeadStatusHistory;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadMessageRepository;
import com.axog.crm.repository.LeadStatusHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LeadService {

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private EmployeeRepository employeeRepo;

    @Autowired
    private LeadStatusHistoryRepository historyRepo;

    @Autowired
    private LeadAssignmentRepository assignmentRepo;

    @Autowired
    private LeadMessageRepository messageRepo;

    private String currentUser() {
        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null) ? auth.getName() : "anonymousUser";
    }

    private Employee currentEmployee() {
        String username = currentUser();
        return employeeRepo.findByUsername(username).orElse(null);
    }

    private boolean isAllDistricts(Employee emp) {
        if (emp == null)
            return true;
        return emp.getRole() == com.axog.crm.enums.Role.SUPER_ADMIN
                || "ALL".equalsIgnoreCase(emp.getAssignedDistricts());
    }

    private List<String> districtList(Employee emp) {
        if (isAllDistricts(emp))
            return Collections.singletonList("__NEVER_MATCH__");
        List<String> d = emp.getDistrictList();
        return d.isEmpty() ? Collections.singletonList("__NEVER_MATCH__") : d;
    }

    public Page<LeadResponse> getLeads(String statusStr, String assignStatusStr, String district, String stateName,
            String work, Long assignedTo, String fromDateStr, String toDateStr, String search, int page, int size) {
        Employee emp = currentEmployee();
        boolean allDistricts = isAllDistricts(emp);
        List<String> districts = districtList(emp);

        List<LeadStatus> statusList = new ArrayList<>();
        boolean includeUnassigned = false;
        if (statusStr != null && !statusStr.isEmpty()) {
            for (String s : statusStr.split(",")) {
                if ("UNASSIGNED".equalsIgnoreCase(s.trim())) {
                    includeUnassigned = true;
                } else {
                    try {
                        statusList.add(LeadStatus.valueOf(s.trim()));
                    } catch (IllegalArgumentException ignored) {}
                }
            }
        }
        boolean hasStatus = !statusList.isEmpty();

        List<AssignmentStatus> assignStatusList = new ArrayList<>();
        if (assignStatusStr != null && !assignStatusStr.isEmpty()) {
            for (String s : assignStatusStr.split(",")) {
                if ("ASSIGNED_TOTAL".equalsIgnoreCase(s.trim()) || "SENT".equalsIgnoreCase(s.trim())) {
                    // Match any assignment status except UNASSIGNED
                    assignStatusList.add(AssignmentStatus.SEND);
                    assignStatusList.add(AssignmentStatus.SENT);
                    assignStatusList.add(AssignmentStatus.ACCEPTED);
                    assignStatusList.add(AssignmentStatus.EXPIRED);
                    assignStatusList.add(AssignmentStatus.RECALLED);
                } else if ("UNASSIGNED".equalsIgnoreCase(s.trim())) {
                    includeUnassigned = true;
                    assignStatusList.add(AssignmentStatus.UNASSIGNED);
                } else {
                    try {
                        assignStatusList.add(AssignmentStatus.valueOf(s.trim()));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        }
        
        // Also if statusStr contains UNASSIGNED, add it to assignStatusList
        if (includeUnassigned && !assignStatusList.contains(AssignmentStatus.UNASSIGNED)) {
            assignStatusList.add(AssignmentStatus.UNASSIGNED);
        }

        boolean hasAssignStatus = !assignStatusList.isEmpty() || includeUnassigned;

        LocalDateTime fromDate = null;
        if (fromDateStr != null && !fromDateStr.isEmpty()) {
            fromDate = LocalDate.parse(fromDateStr).atStartOfDay();
        }

        LocalDateTime toDate = null;
        if (toDateStr != null && !toDateStr.isEmpty()) {
            toDate = LocalDate.parse(toDateStr).atTime(23, 59, 59);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Lead> leads = leadRepo.findWithFilters(hasStatus, statusList, hasAssignStatus, assignStatusList, includeUnassigned,
                district, stateName, work, assignedTo, fromDate, toDate, search, allDistricts, districts, pageable);

        return leads.map(this::convertToResponse);
    }

    public Map<String, Long> getStatusCounts() {
        Employee emp = currentEmployee();
        boolean allDistricts = isAllDistricts(emp);
        List<String> districts = districtList(emp);

        Map<String, Long> counts = new HashMap<>();
        List<Object[]> statusCounts = leadRepo.countGroupedByStatus(allDistricts, districts);
        long total = 0;
        for (Object[] row : statusCounts) {
            long count = (Long) row[1];
            counts.put(row[0].toString(), count);
            total += count;
        }
        counts.put("all", total);

        List<Object[]> assignCounts = leadRepo.countGroupedByAssignmentStatus(allDistricts, districts);
        long unassigned = 0;
        long assignedTotal = 0;
        for (Object[] row : assignCounts) {
            AssignmentStatus as = (AssignmentStatus) row[0];
            long count = (Long) row[1];
            if (as == null || as == AssignmentStatus.UNASSIGNED) {
                unassigned += count;
            } else {
                assignedTotal += count;
            }
        }
        counts.put("UNASSIGNED", unassigned);
        counts.put("ASSIGNED_TOTAL", assignedTotal);

        return counts;
    }

    public LeadResponse getLeadById(Long id) {
        Lead lead = leadRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));
        return convertToResponse(lead);
    }

    @Transactional
    public LeadResponse createLead(LeadCreateRequest req) {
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
        lead.setStatus(req.getStatus());
        lead.setFollowUpDate(req.getFollowUpDate());
        lead.setNote(req.getNote());
        lead.setSource(req.getSource());
        lead.setArea(req.getArea());
        lead.setAssignmentStatus(req.getAssignmentStatus());
        lead.setWorkArea(req.getWorkArea());
        lead.setWorkDate(normalizeWorkDate(req.getWorkDate()));
        lead.setLatitude(req.getLatitude());
        lead.setLongitude(req.getLongitude());
        lead.setCreatedBy(currentUser());

        Lead saved = leadRepo.save(lead);
        return convertToResponse(saved);
    }

    @Transactional
    public LeadResponse updateLead(Long id, LeadCreateRequest req) {
        Lead lead = leadRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));

        if (req.getCustomerName() != null)
            lead.setCustomerName(req.getCustomerName());
        if (req.getMobile() != null)
            lead.setMobile(req.getMobile());
        if (req.getAlternativeMobile() != null)
            lead.setAlternativeMobile(req.getAlternativeMobile());
        if (req.getAddress() != null)
            lead.setAddress(req.getAddress());
        if (req.getPincode() != null)
            lead.setPincode(req.getPincode());
        if (req.getDistrict() != null)
            lead.setDistrict(req.getDistrict());
        if (req.getState() != null)
            lead.setState(req.getState());
        if (req.getConstructionWork() != null)
            lead.setConstructionWork(req.getConstructionWork());
        if (req.getBudget() != null)
            lead.setBudget(req.getBudget());
        if (req.getStatus() != null)
            lead.setStatus(req.getStatus());
        if (req.getFollowUpDate() != null)
            lead.setFollowUpDate(req.getFollowUpDate());
        if (req.getNote() != null)
            lead.setNote(req.getNote());
        if (req.getSource() != null)
            lead.setSource(req.getSource());
        if (req.getArea() != null)
            lead.setArea(req.getArea());
        if (req.getAssignmentStatus() != null)
            lead.setAssignmentStatus(req.getAssignmentStatus());
        if (req.getWorkArea() != null)
            lead.setWorkArea(req.getWorkArea());
        if (req.getWorkDate() != null)
            lead.setWorkDate(normalizeWorkDate(req.getWorkDate()));
        if (req.getLatitude() != null)
            lead.setLatitude(req.getLatitude());
        if (req.getLongitude() != null)
            lead.setLongitude(req.getLongitude());

        Lead saved = leadRepo.save(lead);
        return convertToResponse(saved);
    }

    @Transactional
    public void deleteLead(Long id) {
        Lead lead = leadRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));
        
        // Delete associated records first to avoid foreign key constraints
        messageRepo.deleteAll(messageRepo.findByLeadIdOrderByCreatedAtAsc(id));
        historyRepo.deleteAll(historyRepo.findByLeadIdOrderByChangedAtDesc(id));
        assignmentRepo.deleteAll(assignmentRepo.findByLeadIdOrderByCreatedAtDesc(id));

        // Finally delete the lead
        leadRepo.delete(lead);
    }

    @Transactional
    public LeadResponse updateStatus(Long id, LeadStatusUpdateRequest req) {
        Lead lead = leadRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));

        LeadStatus oldStatus = lead.getStatus();
        lead.setStatus(req.getStatus());
        if (req.getNote() != null)
            lead.setNote(req.getNote());
        if (req.getFollowUpDate() != null)
            lead.setFollowUpDate(req.getFollowUpDate());
        if (req.getAssignmentStatus() != null)
            lead.setAssignmentStatus(req.getAssignmentStatus());
        if (req.getWorkArea() != null)
            lead.setWorkArea(req.getWorkArea());
        if (req.getWorkDate() != null)
            lead.setWorkDate(normalizeWorkDate(req.getWorkDate()));

        Lead saved = leadRepo.save(lead);

        // Save history
        LeadStatusHistory history = new LeadStatusHistory();
        history.setLead(saved);
        history.setFromStatus(oldStatus);
        history.setToStatus(req.getStatus());
        history.setNote(req.getNote());
        history.setChangedBy(currentUser());
        history.setChangedAt(LocalDateTime.now());
        historyRepo.save(history);

        return convertToResponse(saved);
    }

    public List<LeadStatusHistory> getLeadHistory(Long id) {
        return historyRepo.findByLeadIdOrderByChangedAtDesc(id);
    }

    public List<LeadResponse> getFollowUps(String dateStr, Long adminId) {
        Employee emp = currentEmployee();
        
        if (adminId != null) {
            Employee targetAdmin = employeeRepo.findById(adminId).orElse(null);
            if (targetAdmin != null && (emp.isSuperAdmin() || emp.getId().equals(adminId))) {
                emp = targetAdmin;
            }
        }

        boolean allDistricts = isAllDistricts(emp);
        List<String> districts = districtList(emp);

        LocalDate date;
        if (dateStr == null || dateStr.isEmpty()) {
            date = LocalDate.now();
        } else {
            try {
                date = LocalDate.parse(dateStr, java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (Exception e) {
                date = LocalDate.now();
            }
        }

        List<Lead> leads = leadRepo.findByFollowUpDate(date, allDistricts, districts);
        return leads.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    public List<LeadResponse> getWorkTracking(String date) {
        Employee emp = currentEmployee();
        boolean allDistricts = isAllDistricts(emp);
        List<String> districts = districtList(emp);

        List<Lead> leads;
        if (date != null && !date.isEmpty() && !"all".equalsIgnoreCase(date)) {
            leads = leadRepo.findByWorkDate(date, allDistricts, districts);
        } else {
            leads = leadRepo.findByWorkDateNotNull(allDistricts, districts);
        }
        return leads.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    private LeadResponse convertToResponse(Lead l) {
        LeadResponse r = LeadResponse.from(l);
        List<LeadAssignment> assignments = assignmentRepo.findByLeadIdOrderByCreatedAtDesc(l.getId());
        String finalizedContractorName = "—";
        for (LeadAssignment a : assignments) {
            if (a.getContractorAction() == com.axog.crm.enums.ContractorAction.SITE_FINAL) {
                if (a.getContractor() != null) {
                    finalizedContractorName = a.getContractor().getContractorName();
                }
                break;
            }
        }
        r.setFinalizedContractorName(finalizedContractorName);

        if (!assignments.isEmpty()) {
            r.setTotalContractorsSent((long) assignments.size());
            r.setLastContractorName(assignments.get(0).getContractor().getContractorName());
            r.setLastSentAt(assignments.get(0).getCreatedAt());
            r.setAssignmentId(assignments.get(0).getId());
        } else {
            r.setTotalContractorsSent(0L);
            r.setLastContractorName("—");
            r.setLastSentAt(null);
            r.setAssignmentId(null);
        }
        return r;
    }

    public Map<String, Object> getDashboardStats(boolean allDistricts, List<String> districts) {
        Map<String, Object> stats = new HashMap<>();

        long todayLeads = leadRepo.countTodayLeads(allDistricts, districts);
        stats.put("todayLeads", todayLeads);

        LocalDate today = LocalDate.now();
        long todayFollowUps = leadRepo.countTodayFollowUps(today, allDistricts, districts);
        stats.put("todayFollowUps", todayFollowUps);

        List<Object[]> statusCounts = leadRepo.countGroupedByStatus(allDistricts, districts);
        long totalLeads = 0;
        for (Object[] row : statusCounts) {
            String status = row[0].toString();
            long count = (Long) row[1];
            stats.put(status.toLowerCase() + "Leads", count);
            totalLeads += count;
        }
        stats.put("totalLeads", totalLeads);

        List<Object[]> assignCounts = leadRepo.countGroupedByAssignmentStatus(allDistricts, districts);
        long unassigned = 0;
        for (Object[] row : assignCounts) {
            AssignmentStatus as = (AssignmentStatus) row[0];
            long count = (Long) row[1];
            if (as == null || as == AssignmentStatus.UNASSIGNED) {
                unassigned += count;
            }
        }
        stats.put("unassignedLeads", unassigned);

        return stats;
    }

    @javax.annotation.PostConstruct
    @Transactional
    public void initWorkDates() {
        // This was in the logs, keeping it as placeholder or skeleton
        // System.out.println("Init work dates called");
    }

    private void resetDatabase() {
        // This was in the logs, keeping it as skeleton but commented out or empty to
        // prevent accidental data loss
        // System.out.println("Reset database called");
    }

    private String normalizeWorkDate(String rawDate) {
        if (rawDate == null || rawDate.trim().isEmpty()) {
            return null;
        }
        String clean = rawDate.trim();

        // 1. Matches MM/YYYY (e.g., 05/2026 or 5/2026)
        if (clean.matches("^\\d{1,2}/\\d{4}$")) {
            String[] parts = clean.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt(parts[1]);
            return String.format("%02d/%d", month, year);
        }

        // 2. Matches YYYY-MM (e.g., 2026-05)
        if (clean.matches("^\\d{4}-\\d{1,2}$")) {
            String[] parts = clean.split("-");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            return String.format("%02d/%d", month, year);
        }

        // 3. Matches MM-YYYY (e.g., 05-2026)
        if (clean.matches("^\\d{1,2}-\\d{4}$")) {
            String[] parts = clean.split("-");
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt(parts[1]);
            return String.format("%02d/%d", month, year);
        }

        // 4. Matches Month Name Year (e.g., "June 2026", "Jun 2026", "May 2026")
        String lower = clean.toLowerCase();
        String[] months = { "january", "february", "march", "april", "may", "june", "july", "august", "september",
                "october", "november", "december" };
        String[] shortMonths = { "jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec" };

        for (int i = 0; i < 12; i++) {
            if (lower.startsWith(months[i])) {
                String yearPart = lower.substring(months[i].length()).trim();
                if (yearPart.matches("^\\d{4}$")) {
                    return String.format("%02d/%s", i + 1, yearPart);
                }
            }
            if (lower.startsWith(shortMonths[i])) {
                String yearPart = lower.substring(shortMonths[i].length()).trim();
                if (yearPart.matches("^\\d{4}$")) {
                    return String.format("%02d/%s", i + 1, yearPart);
                }
            }
        }

        return clean; // fallback to original input
    }
}
