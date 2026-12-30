package com.axog.crm.service;

import com.axog.crm.dto.request.LeadCreateRequest;
import com.axog.crm.dto.request.LeadStatusUpdateRequest;
import com.axog.crm.dto.response.LeadResponse;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.LeadStatusHistory;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.exception.BadRequestException;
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

    @Autowired
    private com.axog.crm.repository.ContractorRepository contractorRepo;

    @Autowired(required = false)
    private GeocodingService geocodingService;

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

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Page<LeadResponse> getLeads(String statusStr, String assignStatusStr, String district, String stateName,
            String work, Long assignedTo, String fromDateStr, String toDateStr, String search, int page, int size) {
        Employee emp = currentEmployee();
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Lead> leads = queryFilteredLeads(emp, statusStr, assignStatusStr, district, stateName,
                work, assignedTo, fromDateStr, toDateStr, search, pageable);

        List<LeadResponse> responseList = convertToResponseList(leads.getContent());
        return new org.springframework.data.domain.PageImpl<>(responseList, pageable, leads.getTotalElements());
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public int countForExport(Employee emp, String statusStr, String assignStatusStr, String district,
            String stateName, String work, Long assignedTo, String fromDateStr, String toDateStr, String search) {
        Employee effectiveEmp = emp != null ? emp : currentEmployee();
        Page<Lead> leads = queryFilteredLeads(effectiveEmp, statusStr, assignStatusStr, district, stateName,
                work, assignedTo, fromDateStr, toDateStr, search, PageRequest.of(0, 1));
        int total = (int) Math.min(Integer.MAX_VALUE, leads.getTotalElements());
        if (total <= 0) {
            throw new BadRequestException("No leads found for selected filters");
        }
        return total;
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public byte[] exportExcelForEmployee(Employee emp, String statusStr, String assignStatusStr, String district,
            String stateName, String work, Long assignedTo, String fromDateStr, String toDateStr,
            String search, String density) {
        Employee effectiveEmp = emp != null ? emp : currentEmployee();
        Page<Lead> leads = queryFilteredLeads(effectiveEmp, statusStr, assignStatusStr, district, stateName,
                work, assignedTo, fromDateStr, toDateStr, search,
                PageRequest.of(0, 100000, Sort.by("id").descending()));
        if (leads.getContent().isEmpty()) {
            throw new BadRequestException("No leads found for selected filters");
        }
        List<LeadResponse> responseList = convertToResponseList(leads.getContent());
        return com.axog.crm.util.LeadExcelExporter.export(responseList, density);
    }

    private Page<Lead> queryFilteredLeads(Employee emp, String statusStr, String assignStatusStr, String district,
            String stateName, String work, Long assignedTo, String fromDateStr, String toDateStr,
            String search, Pageable pageable) {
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
                String val = s.trim().toUpperCase();
                if ("ASSIGNED_TOTAL".equals(val) || "SENT".equals(val) || "ACCEPTED".equals(val)) {
                    assignStatusList.add(AssignmentStatus.ACCEPTED);
                } else if ("UNASSIGNED".equals(val)) {
                    includeUnassigned = true;
                    if (!assignStatusList.contains(AssignmentStatus.UNASSIGNED))
                        assignStatusList.add(AssignmentStatus.UNASSIGNED);
                    if (!assignStatusList.contains(AssignmentStatus.SEND))
                        assignStatusList.add(AssignmentStatus.SEND);
                    if (!assignStatusList.contains(AssignmentStatus.SENT))
                        assignStatusList.add(AssignmentStatus.SENT);
                    if (!assignStatusList.contains(AssignmentStatus.EXPIRED))
                        assignStatusList.add(AssignmentStatus.EXPIRED);
                    if (!assignStatusList.contains(AssignmentStatus.RECALLED))
                        assignStatusList.add(AssignmentStatus.RECALLED);
                } else {
                    try {
                        assignStatusList.add(AssignmentStatus.valueOf(val));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        }

        if (includeUnassigned) {
            if (!assignStatusList.contains(AssignmentStatus.UNASSIGNED))
                assignStatusList.add(AssignmentStatus.UNASSIGNED);
            if (!assignStatusList.contains(AssignmentStatus.SEND))
                assignStatusList.add(AssignmentStatus.SEND);
            if (!assignStatusList.contains(AssignmentStatus.SENT))
                assignStatusList.add(AssignmentStatus.SENT);
            if (!assignStatusList.contains(AssignmentStatus.EXPIRED))
                assignStatusList.add(AssignmentStatus.EXPIRED);
            if (!assignStatusList.contains(AssignmentStatus.RECALLED))
                assignStatusList.add(AssignmentStatus.RECALLED);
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

        AdminTerritoryFilter adminFilter = resolveAdminTerritory(assignedTo);

        return leadRepo.findWithFilters(hasStatus, statusList, hasAssignStatus, includeUnassigned,
                district, stateName, work, adminFilter.allAdminAreas, adminFilter.adminStates,
                adminFilter.allAdminDistricts, adminFilter.adminDistricts,
                fromDate, toDate, search, allDistricts, districts, pageable);
    }

    /**
     * Resolves an admin's territory filter (assigned states & districts) so lead
     * listings and status counts share the exact same filtering conditions.
     */
    private AdminTerritoryFilter resolveAdminTerritory(Long assignedTo) {
        boolean allAdminAreas = true;
        List<String> adminStates = Collections.singletonList("__NONE__");
        boolean allAdminDistricts = true;
        List<String> adminDistricts = Collections.singletonList("__NONE__");

        if (assignedTo != null) {
            Employee adminEmp = employeeRepo.findById(assignedTo).orElse(null);
            if (adminEmp != null) {
                List<String> empStates = adminEmp.getStateList();
                List<String> empDistricts = adminEmp.getDistrictList();

                boolean empHasAllStates = empStates.isEmpty()
                        || (empStates.size() == 1 && "ALL".equalsIgnoreCase(empStates.get(0)));
                boolean empHasAllDistricts = empDistricts.isEmpty()
                        || (empDistricts.size() == 1 && "ALL".equalsIgnoreCase(empDistricts.get(0)));

                if (!empHasAllStates) {
                    allAdminAreas = false;
                    adminStates = empStates;
                }
                if (!empHasAllDistricts) {
                    allAdminDistricts = false;
                    adminDistricts = empDistricts;
                }
            }
        }
        return new AdminTerritoryFilter(allAdminAreas, adminStates, allAdminDistricts, adminDistricts);
    }

    private static final class AdminTerritoryFilter {
        final boolean allAdminAreas;
        final List<String> adminStates;
        final boolean allAdminDistricts;
        final List<String> adminDistricts;

        AdminTerritoryFilter(boolean allAdminAreas, List<String> adminStates,
                boolean allAdminDistricts, List<String> adminDistricts) {
            this.allAdminAreas = allAdminAreas;
            this.adminStates = adminStates;
            this.allAdminDistricts = allAdminDistricts;
            this.adminDistricts = adminDistricts;
        }
    }

    public Map<String, Long> getStatusCounts() {
        return getStatusCounts(null);
    }

    /**
     * Returns lead counts per status plus ASSIGNED_TOTAL and UNASSIGNED,
     * optionally filtered by the selected admin's territory.
     */
    public Map<String, Long> getStatusCounts(Long assignedTo) {
        Employee emp = currentEmployee();
        boolean allDistricts = isAllDistricts(emp);
        List<String> districts = districtList(emp);
        AdminTerritoryFilter adminFilter = resolveAdminTerritory(assignedTo);

        Map<String, Long> counts = new HashMap<>();
        for (LeadStatus status : LeadStatus.values()) {
            counts.put(status.name(), 0L);
        }

        List<Object[]> statusCounts = leadRepo.countGroupedByStatusWithAdminFilter(
                adminFilter.allAdminAreas, adminFilter.adminStates,
                adminFilter.allAdminDistricts, adminFilter.adminDistricts,
                allDistricts, districts);
        long total = 0;
        for (Object[] row : statusCounts) {
            long count = (Long) row[1];
            counts.put(row[0].toString(), count);
            total += count;
        }
        counts.put("all", total);

        long unassigned = leadRepo.countUnassignedFilteredLeadsWithAdminFilter(
                adminFilter.allAdminAreas, adminFilter.adminStates,
                adminFilter.allAdminDistricts, adminFilter.adminDistricts,
                allDistricts, districts);
        long assignedTotal = leadRepo.countAssignedLeadsWithAdminFilter(
                adminFilter.allAdminAreas, adminFilter.adminStates,
                adminFilter.allAdminDistricts, adminFilter.adminDistricts,
                allDistricts, districts);
        counts.put("UNASSIGNED", unassigned);
        counts.put("ASSIGNED_TOTAL", assignedTotal);

        return counts;
    }

    public LeadResponse getLeadById(Long id) {
        return getLeadById(id, null);
    }

    public LeadResponse getLeadById(Long id, Long contractorId) {
        Lead lead = leadRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));
        LeadResponse r = convertToResponse(lead);
        if (contractorId != null) {
            com.axog.crm.entity.Contractor c = contractorRepo.findById(contractorId).orElse(null);
            if (c != null) {
                r.setDistanceKm(com.axog.crm.util.DistanceCalculator.calculateDistanceKm(lead, c));
                r.setDistanceText(com.axog.crm.util.DistanceCalculator.formatDistanceText(r.getDistanceKm()));
            }
        }
        return r;
    }

    @Transactional
    public LeadResponse createLead(LeadCreateRequest req) {
        validateEnglishOnly(req.getCustomerName(), req.getAddress(), req.getDistrict(), req.getState(),
                req.getConstructionWork(), req.getBudget(), req.getNote(), req.getArea(), req.getWorkArea(),
                req.getAlternativeMobile());

        Lead lead = new Lead();
        lead.setCustomerName(req.getCustomerName());
        lead.setMobile(req.getMobile());
        lead.setAlternativeMobile(req.getAlternativeMobile());
        String cleanDist = com.axog.crm.util.AddressSanitizer.cleanDistrictName(req.getDistrict());
        lead.setDistrict(cleanDist);
        lead.setAddress(com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(req.getAddress(), cleanDist));
        lead.setPincode(req.getPincode());
        lead.setState(req.getState());
        lead.setConstructionWork(req.getConstructionWork());
        lead.setBudget(req.getBudget());
        lead.setStatus(req.getStatus() != null ? req.getStatus() : LeadStatus.HOT);
        lead.setFollowUpDate(req.getFollowUpDate());
        lead.setNote(req.getNote());
        lead.setSource(req.getSource() != null && !req.getSource().trim().isEmpty() ? req.getSource() : "MANUAL");
        lead.setArea(com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(req.getArea(), cleanDist));
        lead.setAssignmentStatus(req.getAssignmentStatus());
        lead.setWorkArea(req.getWorkArea());
        lead.setWorkDate(normalizeWorkDate(req.getWorkDate()));
        java.math.BigDecimal finalLat = req.getLatitude();
        java.math.BigDecimal finalLng = req.getLongitude();
        if ((finalLat == null || finalLng == null) && geocodingService != null) {
            double[] coords = tryGeocodeLead(lead.getArea(), lead.getAddress(), lead.getDistrict(), lead.getState(), lead.getPincode());
            if (coords != null) {
                finalLat = java.math.BigDecimal.valueOf(coords[0]);
                finalLng = java.math.BigDecimal.valueOf(coords[1]);
            }
        }
        lead.setLatitude(finalLat);
        lead.setLongitude(finalLng);
        lead.setCreatedBy(currentUser());

        Lead saved = leadRepo.save(lead);
        return convertToResponse(saved);
    }

    private double[] tryGeocodeLead(String area, String address, String district, String state, String pincode) {
        if (geocodingService == null) return null;
        try {
            StringBuilder q = new StringBuilder();
            if (area != null && !area.trim().isEmpty()) {
                q.append(area.trim());
            } else if (address != null && !address.trim().isEmpty()) {
                q.append(address.trim());
            } else if (pincode != null && !pincode.trim().isEmpty()) {
                q.append(pincode.trim());
            }
            if (district != null && !district.trim().isEmpty()) {
                if (q.length() > 0) q.append(", ");
                q.append(district.trim());
            }
            if (state != null && !state.trim().isEmpty()) {
                if (q.length() > 0) q.append(", ");
                q.append(state.trim());
            }
            if (pincode != null && !pincode.trim().isEmpty() && q.indexOf(pincode.trim()) < 0) {
                if (q.length() > 0) q.append(" ");
                q.append(pincode.trim());
            }
            if (q.length() == 0) return null;
            q.append(", India");
            return geocodingService.geocode(q.toString());
        } catch (Exception ignored) {
            return null;
        }
    }

    @Transactional
    public LeadResponse updateLead(Long id, LeadCreateRequest req) {
        Lead lead = leadRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));

        validateEnglishOnly(req.getCustomerName(), req.getAddress(), req.getDistrict(), req.getState(),
                req.getConstructionWork(), req.getBudget(), req.getNote(), req.getArea(), req.getWorkArea(),
                req.getAlternativeMobile());

        if (req.getCustomerName() != null)
            lead.setCustomerName(req.getCustomerName());
        if (req.getMobile() != null)
            lead.setMobile(req.getMobile());
        if (req.getAlternativeMobile() != null)
            lead.setAlternativeMobile(req.getAlternativeMobile());

        String distToUse = req.getDistrict() != null
                ? com.axog.crm.util.AddressSanitizer.cleanDistrictName(req.getDistrict())
                : lead.getDistrict();

        boolean locationChanged = false;
        if (req.getDistrict() != null && !java.util.Objects.equals(distToUse, lead.getDistrict())) {
            lead.setDistrict(distToUse);
            locationChanged = true;
        } else if (req.getDistrict() != null) {
            lead.setDistrict(distToUse);
        }
        if (req.getAddress() != null)
            lead.setAddress(com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(req.getAddress(), distToUse));
        if (req.getPincode() != null) {
            if (!java.util.Objects.equals(req.getPincode(), lead.getPincode())) locationChanged = true;
            lead.setPincode(req.getPincode());
        }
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
        if (req.getNote() != null && !req.getNote().trim().isEmpty())
            lead.setNote(req.getNote().trim());
        if (req.getSource() != null)
            lead.setSource(req.getSource());
        if (req.getArea() != null) {
            String cleanArea = com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(req.getArea(), distToUse);
            if (!java.util.Objects.equals(cleanArea, lead.getArea())) locationChanged = true;
            lead.setArea(cleanArea);
        }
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

        if ((lead.getLatitude() == null || lead.getLongitude() == null)
                || (locationChanged && req.getLatitude() == null && req.getLongitude() == null)) {
            double[] coords = tryGeocodeLead(lead.getArea(), lead.getAddress(), lead.getDistrict(), lead.getState(), lead.getPincode());
            if (coords != null) {
                lead.setLatitude(java.math.BigDecimal.valueOf(coords[0]));
                lead.setLongitude(java.math.BigDecimal.valueOf(coords[1]));
            }
        }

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

        String normalizedNote = (req.getNote() != null && !req.getNote().trim().isEmpty())
                ? req.getNote().trim()
                : null;
        if (normalizedNote != null)
            lead.setNote(normalizedNote);

        boolean hadFollowUp = lead.getFollowUpDate() != null;
        boolean reminderCleared = false;
        if (req.isClearFollowUpDate()) {
            if (hadFollowUp) {
                reminderCleared = true;
            }
            lead.setFollowUpDate(null);
        } else if (req.getFollowUpDate() != null) {
            lead.setFollowUpDate(req.getFollowUpDate());
        }
        if (req.getAssignmentStatus() != null)
            lead.setAssignmentStatus(req.getAssignmentStatus());
        if (req.getWorkArea() != null)
            lead.setWorkArea(req.getWorkArea());
        if (req.isClearWorkDate()) {
            LeadStatus effectiveStatus = req.getStatus() != null ? req.getStatus() : lead.getStatus();
            if (effectiveStatus != LeadStatus.CANCELLED
                    && effectiveStatus != LeadStatus.NOT_INTERESTED
                    && effectiveStatus != LeadStatus.WORK_STARTED) {
                throw new BadRequestException(
                        "Work reminder can only be dismissed for Cancelled, Not Interested, or Work Started leads.");
            }
            lead.setWorkDate(null);
        } else if (req.getWorkDate() != null) {
            lead.setWorkDate(normalizeWorkDate(req.getWorkDate()));
        }

        Lead saved = leadRepo.save(lead);

        // Save history
        LeadStatusHistory history = new LeadStatusHistory();
        history.setLead(saved);
        history.setFromStatus(oldStatus);
        history.setToStatus(req.getStatus());
        history.setNote(normalizedNote);
        history.setChangedBy(currentUser());
        history.setChangedAt(LocalDateTime.now());
        history.setReminderCleared(reminderCleared);
        historyRepo.save(history);

        return convertToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<com.axog.crm.dto.response.LeadStatusHistoryResponse> getLeadHistory(Long id) {
        return historyRepo.findHistoryResponsesByLeadId(id);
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
        return convertToResponseList(leads);
    }

    public List<LeadResponse> getOverdueFollowUps(Long adminId) {
        Employee emp = currentEmployee();

        if (adminId != null) {
            Employee targetAdmin = employeeRepo.findById(adminId).orElse(null);
            if (targetAdmin != null && (emp.isSuperAdmin() || emp.getId().equals(adminId))) {
                emp = targetAdmin;
            }
        }

        boolean allDistricts = isAllDistricts(emp);
        List<String> districts = districtList(emp);

        List<Lead> leads = leadRepo.findOverdueFollowUps(LocalDate.now(), allDistricts, districts);
        return convertToResponseList(leads);
    }

    private static final class WorkTrackingFilter {
        final boolean filterOld;
        final java.time.YearMonth targetYm;
        final boolean unparseable;
        final java.time.YearMonth currentYm;

        WorkTrackingFilter(boolean filterOld, java.time.YearMonth targetYm, boolean unparseable, java.time.YearMonth currentYm) {
            this.filterOld = filterOld;
            this.targetYm = targetYm;
            this.unparseable = unparseable;
            this.currentYm = currentYm;
        }
    }

    private WorkTrackingFilter resolveWorkTrackingFilter(String date) {
        java.time.YearMonth currentYm = java.time.YearMonth.now();
        boolean filterOld = "old".equalsIgnoreCase(date);
        boolean hasFilter = date != null && !date.trim().isEmpty() && !"all".equalsIgnoreCase(date) && !filterOld;
        java.time.YearMonth targetYm = hasFilter
                ? com.axog.crm.util.WorkDateNormalizer.parseYearMonth(date)
                : null;
        return new WorkTrackingFilter(filterOld, targetYm, hasFilter && targetYm == null, currentYm);
    }

    @Transactional(readOnly = true)
    public List<LeadResponse> getWorkTracking(String date) {
        WorkTrackingFilter filter = resolveWorkTrackingFilter(date);
        if (filter.unparseable) {
            return Collections.emptyList();
        }

        Employee emp = currentEmployee();
        boolean allDistricts = isAllDistricts(emp);
        List<String> districts = districtList(emp);

        if (filter.targetYm != null) {
            List<String> variants = com.axog.crm.util.WorkDateNormalizer.buildDbLookupVariants(filter.targetYm);
            return leadRepo.findWorkTrackingRowsByWorkDateIn(variants, allDistricts, districts)
                    .stream()
                    .map(com.axog.crm.dto.response.WorkTrackingLeadDto::toLeadResponse)
                    .collect(Collectors.toList());
        }

        List<com.axog.crm.dto.response.WorkTrackingLeadDto> allScheduled =
                leadRepo.findWorkTrackingRowsNotNull(allDistricts, districts);

        return allScheduled.stream()
                .filter(row -> {
                    if (!filter.filterOld) return true;
                    java.time.YearMonth ym = com.axog.crm.util.WorkDateNormalizer.parseYearMonth(row.getWorkDate());
                    return ym != null && ym.isBefore(filter.currentYm);
                })
                .sorted((a, b) -> {
                    java.time.YearMonth ymA = com.axog.crm.util.WorkDateNormalizer.parseYearMonth(a.getWorkDate());
                    java.time.YearMonth ymB = com.axog.crm.util.WorkDateNormalizer.parseYearMonth(b.getWorkDate());
                    if (ymA != null && ymB != null) {
                        int cmp = ymB.compareTo(ymA);
                        if (cmp != 0) return cmp;
                    } else if (ymA != null) {
                        return -1;
                    } else if (ymB != null) {
                        return 1;
                    }
                    return Long.compare(b.getId() != null ? b.getId() : 0L, a.getId() != null ? a.getId() : 0L);
                })
                .map(com.axog.crm.dto.response.WorkTrackingLeadDto::toLeadResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long countWorkTracking(String date) {
        WorkTrackingFilter filter = resolveWorkTrackingFilter(date);
        if (filter.unparseable) {
            return 0L;
        }

        Employee emp = currentEmployee();
        boolean allDistricts = isAllDistricts(emp);
        List<String> districts = districtList(emp);

        if (filter.targetYm != null) {
            List<String> variants = com.axog.crm.util.WorkDateNormalizer.buildDbLookupVariants(filter.targetYm);
            return leadRepo.countByWorkDateIn(variants, allDistricts, districts);
        }

        if (!filter.filterOld) {
            return leadRepo.countByWorkDateNotNull(allDistricts, districts);
        }

        return leadRepo.findScheduledWorkDateStrings(allDistricts, districts).stream()
                .map(com.axog.crm.util.WorkDateNormalizer::parseYearMonth)
                .filter(ym -> ym != null && ym.isBefore(filter.currentYm))
                .count();
    }

    private LeadResponse convertToResponse(Lead l) {
        LeadResponse r = LeadResponse.from(l);
        List<LeadAssignment> assignments = assignmentRepo.findByLeadIdOrderByCreatedAtDesc(l.getId());
        populateAssignmentSummary(l, r, assignments);
        return r;
    }

    private List<LeadResponse> convertToResponseList(List<Lead> leads) {
        if (leads == null || leads.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> leadIds = leads.stream().map(Lead::getId).collect(Collectors.toList());
        List<LeadAssignment> allAssignments = assignmentRepo.findByLeadIdInOrderByCreatedAtDescWithContractor(leadIds);

        Map<Long, List<LeadAssignment>> assignmentsByLead = allAssignments.stream()
                .collect(Collectors.groupingBy(a -> a.getLead().getId()));

        return leads.stream().map(l -> {
            LeadResponse r = LeadResponse.from(l);
            List<LeadAssignment> assignments = assignmentsByLead.getOrDefault(l.getId(), new ArrayList<>());
            assignments.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
            populateAssignmentSummary(l, r, assignments);
            return r;
        }).collect(Collectors.toList());
    }

    private boolean isContractorOtherDistrict(Lead l, com.axog.crm.entity.Contractor c) {
        return l != null && c != null
                && l.getDistrict() != null && !l.getDistrict().trim().isEmpty()
                && !com.axog.crm.util.AddressSanitizer.isSameDistrict(c.getDistrict(), l.getDistrict());
    }

    private void populateAssignmentSummary(Lead l, LeadResponse r, List<LeadAssignment> assignments) {
        String finalizedContractorName = "—";
        com.axog.crm.enums.ContractorStatus finalizedStatus = null;
        String finalizedStatusReason = null;
        Boolean finalizedIsNew = false;
        String finalizedDistrict = null;
        Boolean finalizedOtherDistrict = false;

        for (LeadAssignment a : assignments) {
            if (a.getContractorAction() == com.axog.crm.enums.ContractorAction.SITE_FINAL) {
                if (a.getContractor() != null) {
                    com.axog.crm.entity.Contractor fc = a.getContractor();
                    finalizedContractorName = fc.getContractorName();
                    finalizedStatus = fc.getEffectiveStatus();
                    finalizedStatusReason = fc.getInactiveStatusReason();
                    finalizedIsNew = fc.isNewContractor();
                    finalizedDistrict = com.axog.crm.util.AddressSanitizer.cleanDistrictName(fc.getDistrict());
                    finalizedOtherDistrict = isContractorOtherDistrict(l, fc);
                }
                break;
            }
        }
        r.setFinalizedContractorName(finalizedContractorName);
        r.setFinalizedContractorStatus(finalizedStatus);
        r.setFinalizedContractorStatusReason(finalizedStatusReason);
        r.setFinalizedContractorIsNew(finalizedIsNew);
        r.setFinalizedContractorDistrict(finalizedDistrict);
        r.setFinalizedContractorOtherDistrict(finalizedOtherDistrict);

        if (!assignments.isEmpty()) {
            LeadAssignment primary = assignments.stream()
                    .filter(a -> a.getStatus() != AssignmentStatus.RECALLED)
                    .findFirst()
                    .orElse(assignments.get(0));
            r.setTotalContractorsSent((long) assignments.size());
            if (primary.getContractor() != null) {
                com.axog.crm.entity.Contractor pc = primary.getContractor();
                r.setLastContractorName(pc.getContractorName());
                r.setLastContractorStatus(pc.getEffectiveStatus());
                r.setLastContractorStatusReason(pc.getInactiveStatusReason());
                r.setLastContractorIsNew(pc.isNewContractor());
                r.setLastContractorDistrict(com.axog.crm.util.AddressSanitizer.cleanDistrictName(pc.getDistrict()));
                r.setLastContractorOtherDistrict(isContractorOtherDistrict(l, pc));
            } else {
                r.setLastContractorName("—");
                r.setLastContractorIsNew(false);
                r.setLastContractorDistrict(null);
                r.setLastContractorOtherDistrict(false);
            }
            r.setLastSentAt(primary.getCreatedAt());
            r.setAssignmentId(primary.getId());
            r.setDistanceKm(com.axog.crm.util.DistanceCalculator.calculateDistanceKm(l, primary.getContractor()));
            r.setDistanceText(com.axog.crm.util.DistanceCalculator.formatDistanceText(r.getDistanceKm()));
        } else {
            r.setTotalContractorsSent(0L);
            r.setLastContractorName("—");
            r.setLastSentAt(null);
            r.setAssignmentId(null);
            r.setDistanceKm(null);
            r.setDistanceText(null);
        }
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

        long unassigned = leadRepo.countUnassignedFilteredLeads(allDistricts, districts);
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
        return com.axog.crm.util.WorkDateNormalizer.normalizeForWrite(rawDate);
    }

    private void validateEnglishOnly(String... inputs) {
        if (inputs == null)
            return;
        // Block Devanagari (Marathi/Hindi \u0900-\u097F),
        // other Indic scripts (\u0980-\u0DFF), and Arabic (\u0600-\u06FF)
        java.util.regex.Pattern indic = java.util.regex.Pattern
                .compile("[\\u0600-\\u06FF\\u0900-\\u0D7F]");
        for (String s : inputs) {
            if (s != null && !s.trim().isEmpty()) {
                if (indic.matcher(s).find()) {
                    throw new BadRequestException(
                            "Please enter information in English only. " +
                                    "Marathi/Hindi or other regional languages are not allowed.");
                }
            }
        }
    }
}
