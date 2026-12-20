package com.axog.crm.service;

import com.axog.crm.dto.request.BlockRequest;
import com.axog.crm.dto.request.ContractorCreateRequest;
import com.axog.crm.dto.request.GradeUpdateRequest;
import com.axog.crm.dto.request.SubscriptionRequest;
import com.axog.crm.dto.request.WarningLevelUpdateRequest;
import com.axog.crm.dto.response.ContractorResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.util.AddressSanitizer;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.Subscription;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.SubscriptionRepository;
import com.axog.crm.repository.SubscriptionPackageRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ContractorService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    private final ContractorRepository contractorRepo;
    private final SubscriptionRepository subRepo;
    private final EmployeeRepository empRepo;
    private final SubscriptionPackageRepository packageRepo;
    private final LeadAssignmentRepository assignRepo;
    private final AuditLogService audit;
    private final GeocodingService geocodingService;
    private final PushNotificationService pushNotificationService;
    private final WhatsAppService whatsAppService;

    public ContractorService(ContractorRepository contractorRepo,
            SubscriptionRepository subRepo,
            EmployeeRepository empRepo,
            SubscriptionPackageRepository packageRepo,
            LeadAssignmentRepository assignRepo,
            AuditLogService audit,
            GeocodingService geocodingService,
            PushNotificationService pushNotificationService,
            WhatsAppService whatsAppService) {
        this.contractorRepo = contractorRepo;
        this.subRepo = subRepo;
        this.empRepo = empRepo;
        this.packageRepo = packageRepo;
        this.assignRepo = assignRepo;
        this.audit = audit;
        this.geocodingService = geocodingService;
        this.pushNotificationService = pushNotificationService;
        this.whatsAppService = whatsAppService;
    }

    private String currentUser() {
        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null) ? auth.getName() : "anonymousUser";
    }

    // â”€â”€ CREATE â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @Transactional
    public ContractorResponse create(ContractorCreateRequest req) {
        if (contractorRepo.existsByMobile(req.getMobile()))
            throw new BadRequestException("Mobile '" + req.getMobile() + "' already registered");

        validateEnglishOnly(req.getContractorName(), req.getFirmName(), req.getHomeAddress(), req.getOfficeAddress(), req.getArea(), req.getLandmark());

        Contractor c = new Contractor();
        c.setContractorName(req.getContractorName());
        c.setFirmName(req.getFirmName());
        c.setMobile(req.getMobile());
        c.setAltMobile(req.getAltMobile());
        c.setEmail(req.getEmail());
        c.setPincode(req.getPincode() != null ? req.getPincode().trim() : null);
        String cleanDist = AddressSanitizer.cleanDistrictName(req.getDistrict());
        c.setDistrict(cleanDist);
        c.setState(req.getState() != null ? req.getState().trim() : null);
        c.setHomeAddress(AddressSanitizer.sanitizeStreetAddress(req.getHomeAddress(), cleanDist, c.getState(), c.getPincode()));
        c.setOfficeAddress(AddressSanitizer.sanitizeStreetAddress(req.getOfficeAddress(), cleanDist, c.getState(), c.getPincode()));
        c.setArea(AddressSanitizer.deduplicateCityDistrict(req.getArea() != null ? req.getArea().trim() : null, cleanDist));
        c.setLandmark(req.getLandmark() != null ? req.getLandmark().trim() : null);
        c.setLatitude(req.getLatitude());
        c.setLongitude(req.getLongitude());
        c.setServicePincodes(req.getServicePincodes());
        c.setServiceDistricts(cleanAndLimitDistricts(req.getServiceDistricts()));
        c.setExperienceYears(req.getExperienceYears());
        c.setGstNumber(req.getGstNumber());
        c.setWorkCategories(req.getWorkCategories());
        c.setWorkingPattern(req.getWorkingPattern());
        validateDistrictAccess(c.getDistrict());
        c.setGrade(req.getGrade() != null ? req.getGrade() : 0);
        c.setPackagePlan(req.getPackagePlan());
        c.setPackageAmount(req.getPackageAmount() != null ? req.getPackageAmount() : 0);
        String username = currentUser();
        if ("anonymousUser".equals(username)) {
            c.setStatus(ContractorStatus.PENDING_APPROVAL);
            c.setSelfRegistered(true);
            c.setRegistrationStatus(com.axog.crm.enums.RegistrationStatus.PENDING);
            c.setRegisteredBy("SELF");
        } else {
            c.setStatus(ContractorStatus.ACTIVE);
            c.setRegisteredBy(username);
            empRepo.findByUsername(username).ifPresent(c::setRegisteredByEmployee);
        }

        // Subscription dates if provided
        if (req.getSubscriptionStart() != null && !req.getSubscriptionStart().isEmpty()) {
            try {
                c.setSubscriptionStart(LocalDate.parse(req.getSubscriptionStart()));
            } catch (Exception e) {
            }
        }
        if (req.getSubscriptionExpiry() != null && !req.getSubscriptionExpiry().isEmpty()) {
            try {
                c.setSubscriptionExpiry(LocalDate.parse(req.getSubscriptionExpiry()));
            } catch (Exception e) {
            }
        }


        if (req.getIsLazy() != null) {
            c.setIsLazy(req.getIsLazy());
            if (Boolean.TRUE.equals(req.getIsLazy()) && c.getStatus() == ContractorStatus.ACTIVE) {
                c.setStatus(ContractorStatus.LAZY_PROFILE);
            }
        }

        if (req.getWarningLevel() != null) {
            if (req.getWarningLevel() < 0 || req.getWarningLevel() > 3) {
                throw new BadRequestException("warningLevel must be between 0 and 3");
            }
            c.setWarningLevel(req.getWarningLevel());
        }

        Contractor saved = contractorRepo.save(c);

        audit.log("CONTRACTOR_REGISTERED", "CONTRACTOR", saved.getId(),
                null, saved.getContractorName(), null);

        return ContractorResponse.from(saved);
    }

    // ── LIST & EXPORT ─────────────────────────────────────────────────────
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public PagedResponse<ContractorResponse> list(
            String search, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate,
            int page, int size) {
        return list(search, null, district, status, work, hasInterested, fromDate, toDate, page, size);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public PagedResponse<ContractorResponse> list(
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate,
            int page, int size) {

        ContractorFilterContext ctx = buildFilterContext(
                search, stateName, district, status, work, hasInterested, fromDate, toDate);

        Page<Contractor> pg = contractorRepo.findWithFilters(
                ctx.search, ctx.state, ctx.district, ctx.statusEnum,
                ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED,
                ctx.work, hasInterested, ctx.start, ctx.end, ctx.allDistricts, ctx.dList,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));

        List<ContractorResponse> responses = pg.getContent().stream()
                .map(ContractorResponse::from)
                .collect(Collectors.toList());
        populatePerformanceMetricsBatch(responses, ctx.allDistricts, ctx.dList);

        Page<ContractorResponse> mappedPage = new org.springframework.data.domain.PageImpl<>(
                responses, pg.getPageable(), pg.getTotalElements());
        return PagedResponse.from(mappedPage);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public byte[] exportExcel(
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate) {
        return exportExcelForEmployee(null, search, stateName, district, status, work, hasInterested, fromDate, toDate);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public int countForExport(
            Employee emp,
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate) {

        ContractorFilterContext ctx = buildFilterContextForEmployee(
                emp, search, stateName, district, status, work, hasInterested, fromDate, toDate);

        Page<Contractor> pg = contractorRepo.findWithFilters(
                ctx.search, ctx.state, ctx.district, ctx.statusEnum,
                ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED,
                ctx.work, hasInterested, ctx.start, ctx.end, ctx.allDistricts, ctx.dList,
                org.springframework.data.domain.PageRequest.of(0, 1));

        int total = (int) Math.min(Integer.MAX_VALUE, pg.getTotalElements());
        if (total <= 0) {
            throw new BadRequestException("No contractors found for selected filters");
        }
        return total;
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public byte[] exportExcelForEmployee(
            Employee emp,
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate) {

        ContractorFilterContext ctx = buildFilterContextForEmployee(
                emp, search, stateName, district, status, work, hasInterested, fromDate, toDate);

        Page<Contractor> pg = contractorRepo.findWithFilters(
                ctx.search, ctx.state, ctx.district, ctx.statusEnum,
                ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED,
                ctx.work, hasInterested, ctx.start, ctx.end, ctx.allDistricts, ctx.dList,
                org.springframework.data.domain.Pageable.unpaged());

        if (pg.getContent().isEmpty()) {
            throw new BadRequestException("No contractors found for selected filters");
        }

        List<ContractorResponse> responses = pg.getContent().stream()
                .map(ContractorResponse::from)
                .collect(Collectors.toList());
        populatePerformanceMetricsBatch(responses, ctx.allDistricts, ctx.dList);

        return com.axog.crm.util.ContractorExcelExporter.export(responses);
    }

    /**
     * Generates a dedicated Excel (.xlsx) sheet containing contractor email IDs
     * matching the optional filters, skipping blank emails and optionally deduplicating.
     */
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public byte[] exportEmailsExcel(
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate,
            boolean uniqueOnly) {
        return exportEmailsExcelForEmployee(
                null, search, stateName, district, status, work, hasInterested, fromDate, toDate, uniqueOnly);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public int countEmailsForExport(
            Employee emp,
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate,
            boolean uniqueOnly) {
        List<ContractorResponse> emailRows = collectEmailRows(
                emp, search, stateName, district, status, work, hasInterested, fromDate, toDate, uniqueOnly);
        if (emailRows.isEmpty()) {
            throw new BadRequestException("No contractor email IDs found for selected filters");
        }
        return emailRows.size();
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public byte[] exportEmailsExcelForEmployee(
            Employee emp,
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate,
            boolean uniqueOnly) {
        List<ContractorResponse> emailRows = collectEmailRows(
                emp, search, stateName, district, status, work, hasInterested, fromDate, toDate, uniqueOnly);
        if (emailRows.isEmpty()) {
            throw new BadRequestException("No contractor email IDs found for selected filters");
        }
        return com.axog.crm.util.ContractorExcelExporter.exportEmails(emailRows);
    }

    private List<ContractorResponse> collectEmailRows(
            Employee emp,
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate,
            boolean uniqueOnly) {

        ContractorFilterContext ctx = buildFilterContextForEmployee(
                emp, search, stateName, district, status, work, hasInterested, fromDate, toDate);

        Page<Contractor> pg = contractorRepo.findWithFilters(
                ctx.search, ctx.state, ctx.district, ctx.statusEnum,
                ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED,
                ctx.work, hasInterested, ctx.start, ctx.end, ctx.allDistricts, ctx.dList,
                org.springframework.data.domain.Pageable.unpaged());

        List<ContractorResponse> emailRows = new ArrayList<>();
        Set<String> seenEmails = new HashSet<>();

        for (Contractor c : pg.getContent()) {
            String rawEmail = c.getEmail();
            if (rawEmail == null) {
                continue;
            }
            String trimmedEmail = rawEmail.trim();
            if (trimmedEmail.isEmpty()) {
                continue;
            }
            if (uniqueOnly && !seenEmails.add(trimmedEmail.toLowerCase(Locale.ENGLISH))) {
                continue;
            }
            ContractorResponse res = ContractorResponse.from(c);
            res.setEmail(trimmedEmail);
            emailRows.add(res);
        }

        return emailRows;
    }

    private ContractorFilterContext buildFilterContext(
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate) {
        return buildFilterContextForEmployee(null, search, stateName, district, status, work, hasInterested, fromDate, toDate);
    }

    private ContractorFilterContext buildFilterContextForEmployee(
            Employee overrideEmp,
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate) {

        ContractorStatus statusEnum = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = ContractorStatus.valueOf(status);
            } catch (IllegalArgumentException ignored) {
            }
        }

        Employee emp = overrideEmp != null
                ? overrideEmp
                : empRepo.findByUsername(currentUser())
                        .orElseThrow(() -> new ResourceNotFoundException("Employee", "username", currentUser()));

        boolean allDistricts = emp.getRole() == com.axog.crm.enums.Role.SUPER_ADMIN
                || "ALL".equalsIgnoreCase(emp.getAssignedDistricts());
        List<String> dList = Collections.singletonList("__NEVER_MATCH__");

        if (!allDistricts) {
            dList = emp.getDistrictList();
            if (dList.isEmpty())
                dList = Collections.singletonList("__NEVER_MATCH__");
        }

        if (!allDistricts && district != null && !district.trim().isEmpty()) {
            String reqClean = com.axog.crm.util.AddressSanitizer.cleanDistrictName(district.trim());
            boolean allowed = dList.stream().anyMatch(d ->
                    d.equalsIgnoreCase(district.trim())
                    || (reqClean != null && reqClean.equalsIgnoreCase(
                            com.axog.crm.util.AddressSanitizer.cleanDistrictName(d))));
            if (!allowed) {
                throw new BadRequestException("You are not assigned to the district: " + district);
            }
        }

        java.time.LocalDateTime start = null;
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            try {
                start = LocalDate.parse(fromDate).atStartOfDay();
            } catch (Exception ignored) {
            }
        }

        java.time.LocalDateTime end = null;
        if (toDate != null && !toDate.trim().isEmpty()) {
            try {
                end = LocalDate.parse(toDate).atTime(23, 59, 59);
            } catch (Exception ignored) {
            }
        }

        return new ContractorFilterContext(
                blankNull(search), blankNull(stateName), blankNull(district),
                statusEnum, blankNull(work), start, end, allDistricts, dList);
    }

    private void populatePerformanceMetricsBatch(
            List<ContractorResponse> items, boolean allDistricts, List<String> districts) {
        if (items == null || items.isEmpty()) {
            return;
        }
        List<Long> ids = items.stream()
                .map(ContractorResponse::getId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return;
        }

        for (ContractorResponse res : items) {
            resetMetricFields(res);
        }

        List<Object[]> rows;
        if (allDistricts) {
            rows = assignRepo.summarizeActiveMetricsByContractor(ids);
        } else {
            List<String> districtTokens = com.axog.crm.util.AddressSanitizer.expandLowerDistrictTokens(districts);
            if (districtTokens.isEmpty()) {
                return;
            }
            rows = assignRepo.summarizeActiveMetricsByContractorAndDistricts(ids, districtTokens);
        }

        Map<Long, ContractorResponse> byId = new LinkedHashMap<>();
        for (ContractorResponse r : items) {
            if (r.getId() != null) {
                byId.put(r.getId(), r);
            }
        }

        for (Object[] row : rows) {
            Long cid = row[0] != null ? ((Number) row[0]).longValue() : null;
            ContractorResponse res = cid != null ? byId.get(cid) : null;
            if (res == null) continue;

            long assigned = toLong(row[1]);
            long accepted = toLong(row[2]);
            long interested = toLong(row[3]);
            long finals = toLong(row[4]);
            long hot = toLong(row[5]);
            long warm = toLong(row[6]);
            long cold = toLong(row[7]);
            long interestedStatus = toLong(row[8]);

            res.setAssignedCount(assigned);
            res.setTotalLeadsSent((int) assigned);
            res.setAcceptedCount(accepted);
            res.setTotalLeadsAccepted((int) accepted);
            res.setTotalInterestedLeads((int) interested);
            res.setTotalFinals((int) finals);
            res.setHotLeadsCount(hot);
            res.setHotLeadsSent((int) hot);
            res.setWarmLeadsCount(warm);
            res.setWarmLeadsSent((int) warm);
            res.setColdLeadsCount(cold);
            res.setColdLeadsSent((int) cold);
            res.setInterestedLeadsSent((int) interestedStatus);
        }
    }

    private void resetMetricFields(ContractorResponse res) {
        res.setAssignedCount(0L);
        res.setTotalLeadsSent(0);
        res.setAcceptedCount(0L);
        res.setTotalLeadsAccepted(0);
        res.setTotalInterestedLeads(0);
        res.setTotalFinals(0);
        res.setHotLeadsCount(0L);
        res.setWarmLeadsCount(0L);
        res.setColdLeadsCount(0L);
        res.setHotLeadsSent(0);
        res.setWarmLeadsSent(0);
        res.setColdLeadsSent(0);
        res.setInterestedLeadsSent(0);
    }

    private long toLong(Object val) {
        return val != null ? ((Number) val).longValue() : 0L;
    }

    private static final class ContractorFilterContext {
        final String search;
        final String state;
        final String district;
        final ContractorStatus statusEnum;
        final String work;
        final java.time.LocalDateTime start;
        final java.time.LocalDateTime end;
        final boolean allDistricts;
        final List<String> dList;

        ContractorFilterContext(String search, String state, String district, ContractorStatus statusEnum,
                String work, java.time.LocalDateTime start, java.time.LocalDateTime end,
                boolean allDistricts, List<String> dList) {
            this.search = search;
            this.state = state;
            this.district = district;
            this.statusEnum = statusEnum;
            this.work = work;
            this.start = start;
            this.end = end;
            this.allDistricts = allDistricts;
            this.dList = dList;
        }
    }

    // ── GET BY ID ──────────────────────────────────────────────────────────
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ContractorResponse getById(Long id) {
        Contractor c = findOrThrow(id);
        validateContractorViewAccess(c);
        boolean allDistricts = true;
        List<String> dList = Collections.singletonList("__NEVER_MATCH__");
        if (!"anonymousUser".equals(currentUser())) {
            Employee emp = empRepo.findByUsername(currentUser()).orElse(null);
            if (emp != null && !hasUnrestrictedDistrictAccess(emp)) {
                allDistricts = false;
                dList = emp.getDistrictList();
            }
        }
        ContractorResponse res = ContractorResponse.from(c);
        populatePerformanceMetrics(res, allDistricts, dList);
        return res;
    }

    public void populateLiveActiveMetrics(ContractorResponse res) {
        populatePerformanceMetrics(res, true, Collections.emptyList());
    }

    private void populatePerformanceMetrics(ContractorResponse res, boolean allDistricts, List<String> districts) {
        Long id = res.getId();
        List<Object[]> leadStatusCounts;

        if (allDistricts) {
            long assigned = assignRepo.countActiveByContractorId(id);
            long accepted = assignRepo.countByContractorIdAndStatus(id, AssignmentStatus.ACCEPTED);
            long interested = assignRepo.countActiveInterestedByContractorId(id);
            long finals = assignRepo.countActiveFinalsByContractorId(id);
            res.setAssignedCount(assigned);
            res.setTotalLeadsSent((int) assigned);
            res.setAcceptedCount(accepted);
            res.setTotalLeadsAccepted((int) accepted);
            res.setTotalInterestedLeads((int) interested);
            res.setTotalFinals((int) finals);
            leadStatusCounts = assignRepo.countActiveByContractorIdGroupedByLeadStatus(id);
        } else {
            List<String> districtTokens = com.axog.crm.util.AddressSanitizer.expandLowerDistrictTokens(districts);
            if (districtTokens.isEmpty()) {
                res.setAssignedCount(0L);
                res.setTotalLeadsSent(0);
                res.setAcceptedCount(0L);
                res.setTotalLeadsAccepted(0);
                res.setTotalInterestedLeads(0);
                res.setInterestedLeadsSent(0);
                leadStatusCounts = Collections.emptyList();
            } else {
                long assigned = assignRepo.countByContractorIdAndLeadDistricts(id, districtTokens);
                long accepted = assignRepo.countByContractorIdAndStatusAndLeadDistricts(
                        id, AssignmentStatus.ACCEPTED, districtTokens);
                long interested = assignRepo.countByContractorIdAndInterestedTrueAndLeadDistricts(
                        id, districtTokens);
                res.setAssignedCount(assigned);
                res.setTotalLeadsSent((int) assigned);
                res.setAcceptedCount(accepted);
                res.setTotalLeadsAccepted((int) accepted);
                res.setTotalInterestedLeads((int) interested);
                leadStatusCounts = assignRepo.countByContractorIdGroupedByLeadStatusAndLeadDistricts(
                        id, districtTokens);
            }
        }

        res.setHotLeadsCount(0L);
        res.setWarmLeadsCount(0L);
        res.setColdLeadsCount(0L);
        res.setHotLeadsSent(0);
        res.setWarmLeadsSent(0);
        res.setColdLeadsSent(0);
        res.setInterestedLeadsSent(0);

        for (Object[] row : leadStatusCounts) {
            String status = String.valueOf(row[0]);
            long count = ((Number) row[1]).longValue();
            if ("HOT".equals(status)) {
                res.setHotLeadsCount(count);
                res.setHotLeadsSent((int) count);
            } else if ("WARM".equals(status)) {
                res.setWarmLeadsCount(count);
                res.setWarmLeadsSent((int) count);
            } else if ("COLD".equals(status)) {
                res.setColdLeadsCount(count);
                res.setColdLeadsSent((int) count);
            } else if ("INTERESTED".equals(status)) {
                res.setInterestedLeadsSent((int) count);
            }
        }
    }

    // â”€â”€ UPDATE â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @Transactional
    public ContractorResponse update(Long id, ContractorCreateRequest req) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());

        if (req.getContractorName() != null)
            c.setContractorName(req.getContractorName());
        if (req.getFirmName() != null)
            c.setFirmName(req.getFirmName());
        if (req.getMobile() != null && !req.getMobile().trim().isEmpty() && !req.getMobile().equals(c.getMobile())) {
            if (contractorRepo.existsByMobileAndIdNot(req.getMobile(), id)) {
                throw new BadRequestException("Mobile number '" + req.getMobile() + "' is already registered by another contractor.");
            }
            c.setMobile(req.getMobile());
        }

        validateEnglishOnly(req.getContractorName(), req.getFirmName(), req.getHomeAddress(), req.getOfficeAddress(), req.getArea(), req.getLandmark());

        if (req.getAltMobile() != null)
            c.setAltMobile(req.getAltMobile());
        if (req.getEmail() != null)
            c.setEmail(req.getEmail());
        if (req.getLandmark() != null)
            c.setLandmark(req.getLandmark());
        if (req.getServicePincodes() != null)
            c.setServicePincodes(req.getServicePincodes());
        if (req.getServiceDistricts() != null)
            c.setServiceDistricts(cleanAndLimitDistricts(req.getServiceDistricts()));
        if (req.getWorkCategories() != null)
            c.setWorkCategories(req.getWorkCategories());
        if (req.getWorkingPattern() != null)
            c.setWorkingPattern(req.getWorkingPattern());
        if (req.getExperienceYears() != null)
            c.setExperienceYears(req.getExperienceYears());
        if (req.getGstNumber() != null)
            c.setGstNumber(req.getGstNumber());

        boolean locationChanged = false;
        if (req.getPincode() != null && !req.getPincode().trim().isEmpty() && !req.getPincode().equals(c.getPincode())) {
            c.setPincode(req.getPincode().trim());
            locationChanged = true;
        }
        if (req.getDistrict() != null && !req.getDistrict().trim().isEmpty()) {
            String cleanDist = AddressSanitizer.cleanDistrictName(req.getDistrict());
            if (!cleanDist.equals(c.getDistrict())) {
                validateDistrictAccess(cleanDist);
                c.setDistrict(cleanDist);
                locationChanged = true;
            }
        }
        if (req.getState() != null && !req.getState().trim().isEmpty() && !req.getState().equals(c.getState())) {
            c.setState(req.getState().trim());
            locationChanged = true;
        }
        if (req.getArea() != null) {
            String cleanedArea = AddressSanitizer.deduplicateCityDistrict(req.getArea().trim(), c.getDistrict());
            if (!java.util.Objects.equals(cleanedArea, c.getArea())) {
                c.setArea(cleanedArea);
                locationChanged = true;
            }
        }
        if (req.getHomeAddress() != null)
            c.setHomeAddress(AddressSanitizer.sanitizeStreetAddress(req.getHomeAddress(), c.getDistrict(), c.getState(), c.getPincode()));
        if (req.getOfficeAddress() != null)
            c.setOfficeAddress(AddressSanitizer.sanitizeStreetAddress(req.getOfficeAddress(), c.getDistrict(), c.getState(), c.getPincode()));

        if (req.getLatitude() != null) {
            c.setLatitude(req.getLatitude());
        }
        if (req.getLongitude() != null) {
            c.setLongitude(req.getLongitude());
        }

        if (locationChanged && req.getLatitude() == null && req.getLongitude() == null) {
            String geoQuery = (c.getPincode() != null && !c.getPincode().isEmpty()) ? c.getPincode() : c.getDistrict();
            if (geoQuery != null) {
                double[] coords = geocodingService.geocode(geoQuery + ", " + c.getState() + ", India");
                if (coords != null) {
                    c.setLatitude(BigDecimal.valueOf(coords[0]));
                    c.setLongitude(BigDecimal.valueOf(coords[1]));
                }
            }
        }

        if (req.getIsLazy() != null) {
            c.setIsLazy(req.getIsLazy());
            if (Boolean.TRUE.equals(req.getIsLazy())) {
                if (c.getStatus() == ContractorStatus.ACTIVE) {
                    c.setStatus(ContractorStatus.LAZY_PROFILE);
                }
            } else {
                if (c.getStatus() == ContractorStatus.LAZY_PROFILE) {
                    c.setStatus(ContractorStatus.ACTIVE);
                }
            }
        }

        if (req.getWarningLevel() != null) {
            if (req.getWarningLevel() < 0 || req.getWarningLevel() > 3) {
                throw new BadRequestException("warningLevel must be between 0 and 3");
            }
            c.setWarningLevel(req.getWarningLevel());
        }

        if (req.getSubscriptionStart() != null && !req.getSubscriptionStart().trim().isEmpty()) {
            try {
                c.setSubscriptionStart(LocalDate.parse(req.getSubscriptionStart().trim()));
            } catch (Exception ignored) {
            }
        }
        if (req.getSubscriptionExpiry() != null && !req.getSubscriptionExpiry().trim().isEmpty()) {
            try {
                LocalDate exp = LocalDate.parse(req.getSubscriptionExpiry().trim());
                c.setSubscriptionExpiry(exp);
                if (exp.isBefore(LocalDate.now())) {
                    if (c.getStatus() == ContractorStatus.ACTIVE) {
                        c.setStatus(ContractorStatus.SUBSCRIPTION_EXPIRED);
                    }
                } else if (c.getStatus() == ContractorStatus.SUBSCRIPTION_EXPIRED) {
                    c.setStatus(ContractorStatus.ACTIVE);
                }
            } catch (Exception ignored) {
            }
        }
        if (req.getPackagePlan() != null) {
            c.setPackagePlan(req.getPackagePlan());
        }
        if (req.getPackageAmount() != null) {
            c.setPackageAmount(req.getPackageAmount());
        }

        return ContractorResponse.from(contractorRepo.save(c));
    }

    // â”€â”€ APPROVE â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @Transactional
    public ContractorResponse approve(Long id) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());
        
        if (!c.isSubscriptionActive()) {
            throw new com.axog.crm.exception.BadRequestException("Cannot approve contractor without an active and valid membership plan");
        }

        c.setStatus(ContractorStatus.ACTIVE);
        c.setRegistrationStatus(com.axog.crm.enums.RegistrationStatus.APPROVED);
        c.setReviewedBy(currentUser());
        c.setReviewedAt(java.time.LocalDateTime.now());


        Contractor saved = contractorRepo.save(c);
        audit.log("CONTRACTOR_APPROVED", "CONTRACTOR", saved.getId(), null, saved.getContractorName(), null);
        
        try {
            pushNotificationService.notifyProfileApproved(saved);
        } catch (Exception e) {
            // Log but don't fail the approval transaction
        }
        
        try {
            whatsAppService.sendProfileApproved(saved);
        } catch (Exception e) {
            // Log but don't fail the approval transaction
        }
        
        return ContractorResponse.from(saved);
    }

    // â”€â”€ REJECT â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @Transactional
    public ContractorResponse reject(Long id, String reason) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());
        c.setStatus(ContractorStatus.DEACTIVATED);
        c.setRegistrationStatus(com.axog.crm.enums.RegistrationStatus.REJECTED);
        c.setRejectionReason(reason);
        c.setReviewedBy(currentUser());
        c.setReviewedAt(java.time.LocalDateTime.now());
        Contractor saved = contractorRepo.save(c);
        audit.log("CONTRACTOR_REJECTED", "CONTRACTOR", saved.getId(), null, saved.getContractorName(), reason);
        return ContractorResponse.from(saved);
    }

    // âŒ NOT REGISTER âŒ
    @Transactional
    public ContractorResponse markNotRegistered(Long id, String reason) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());
        c.setStatus(ContractorStatus.NOT_REGISTERED);
        c.setRejectionReason(reason);
        c.setReviewedBy(currentUser());
        c.setReviewedAt(java.time.LocalDateTime.now());
        Contractor saved = contractorRepo.save(c);
        audit.log("CONTRACTOR_NOT_REGISTERED", "CONTRACTOR", saved.getId(), null, saved.getContractorName(), reason);

        try {
            pushNotificationService.notifyProfileRejected(saved, reason);
        } catch (Exception e) {
            // Log but don't fail the rejection transaction
        }
        
        try {
            whatsAppService.sendProfileRejected(saved, reason);
        } catch (Exception e) {
            // Log but don't fail the rejection transaction
        }

        return ContractorResponse.from(saved);
    }

    private boolean hasUnrestrictedDistrictAccess(Employee emp) {
        return emp == null
                || emp.getRole() == com.axog.crm.enums.Role.SUPER_ADMIN
                || "ALL".equalsIgnoreCase(emp.getAssignedDistricts());
    }

    private void validateContractorViewAccess(Contractor c) {
        if ("anonymousUser".equals(currentUser()))
            return;
        Employee emp = empRepo.findByUsername(currentUser()).orElse(null);
        if (emp != null && !hasUnrestrictedDistrictAccess(emp)) {
            if (!com.axog.crm.util.AddressSanitizer.contractorServesAnyDistrict(
                    c.getDistrict(), c.getServiceDistricts(), emp.getDistrictList())) {
                throw new BadRequestException("You can only view contractors serving your assigned districts.");
            }
        }
    }

    private void validateDistrictAccess(String contractorDistrict) {
        if ("anonymousUser".equals(currentUser()))
            return;
        Employee emp = empRepo.findByUsername(currentUser()).orElse(null);
        if (emp != null && emp.getRole() != com.axog.crm.enums.Role.SUPER_ADMIN
                && !"ALL".equalsIgnoreCase(emp.getAssignedDistricts())) {
            List<String> list = emp.getDistrictList();
            boolean match = false;
            for (String d : list) {
                if (d.equalsIgnoreCase(contractorDistrict)) {
                    match = true;
                    break;
                }
            }
            if (!match) {
                throw new BadRequestException("You can only manage contractors in your assigned districts.");
            }
        }
    }

    // â”€â”€ UPDATE GRADE â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @Transactional
    public ContractorResponse updateGrade(Long id, GradeUpdateRequest req) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());
        int old = c.getGrade();
        c.setGrade(req.getGrade());
        Contractor saved = contractorRepo.save(c);

        // AUDIT LOG â€” mandatory per contract
        audit.log("GRADE_CHANGE", "CONTRACTOR", id,
                String.valueOf(old), String.valueOf(req.getGrade()),
                req.getReason());

        // 3 finals â†’ auto Free 5-Year membership
        checkFiveYearEligibility(saved);

        return ContractorResponse.from(saved);
    }

    // ── UPDATE WARNING LEVEL ──────────────────────────────────────────────
    @Transactional
    public ContractorResponse updateWarningLevel(Long id, WarningLevelUpdateRequest req) {
        if (req == null || req.getWarningLevel() == null) {
            throw new BadRequestException("warningLevel is required");
        }
        return updateWarningLevel(id, req.getWarningLevel(), req.getReason());
    }

    @Transactional
    public ContractorResponse updateWarningLevel(Long id, Integer level, String reason) {
        if (level == null) {
            throw new BadRequestException("warningLevel is required");
        }
        if (level < 0 || level > 3) {
            throw new BadRequestException("warningLevel must be between 0 and 3");
        }
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());
        int oldLevel = c.getWarningLevel();
        c.setWarningLevel(level);
        Contractor saved = contractorRepo.save(c);

        String note = (level == 0)
                ? "Warning cleared"
                : (reason != null && !reason.trim().isEmpty() ? reason : "Warning level updated to " + level);

        audit.log("WARNING_LEVEL_CHANGE", "CONTRACTOR", id,
                String.valueOf(oldLevel), String.valueOf(level), note);

        return ContractorResponse.from(saved);
    }

    // â”€â”€ BLOCK â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @Transactional
    public ContractorResponse block(Long id, BlockRequest req) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());
        c.setStatus(ContractorStatus.BLOCKED);
        c.setBlockReason(req.getReason());
        Contractor saved = contractorRepo.save(c);
        audit.log("BLOCK", "CONTRACTOR", id,
                "ACTIVE", "BLOCKED", req.getReason());
        return ContractorResponse.from(saved);
    }

    // â”€â”€ UNBLOCK â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @Transactional
    public ContractorResponse unblock(Long id) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());
        String oldStatus = c.getStatus() != null ? c.getStatus().name() : "UNKNOWN";
        c.setStatus(ContractorStatus.ACTIVE);
        c.setBlockReason(null);
        if (Boolean.TRUE.equals(c.getIsLazy())) {
            c.setIsLazy(false);
        }
        Contractor saved = contractorRepo.save(c);
        audit.log("UNBLOCK", "CONTRACTOR", id,
                oldStatus, "ACTIVE", "Unblocked by admin");
        return ContractorResponse.from(saved);
    }

    @Transactional
    public ContractorResponse markLazyProfile(Long id) {
        return setLazyStatus(id, true);
    }

    @Transactional
    public ContractorResponse setLazyStatus(Long id, boolean isLazy) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());
        Boolean oldLazy = c.getIsLazy();
        c.setIsLazy(isLazy);
        if (isLazy) {
            if (c.getStatus() == ContractorStatus.ACTIVE) {
                c.setStatus(ContractorStatus.LAZY_PROFILE);
            }
        } else {
            if (c.getStatus() == ContractorStatus.LAZY_PROFILE) {
                c.setStatus(ContractorStatus.ACTIVE);
            }
        }
        Contractor saved = contractorRepo.save(c);
        audit.log("UPDATE_LAZY_STATUS", "CONTRACTOR", id,
                String.valueOf(oldLazy), String.valueOf(isLazy),
                "Contractor isLazy set to " + isLazy + " (status: " + saved.getStatus() + ")");
        return ContractorResponse.from(saved);
    }


    // â”€â”€ ACTIVATE SUBSCRIPTION â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @Transactional
    public ContractorResponse activateSubscription(Long id, SubscriptionRequest req) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());



        LocalDate start, expiry;
        try {
            start = LocalDate.parse(req.getStartDate());
            expiry = LocalDate.parse(req.getExpiryDate());
        } catch (Exception e) {
            throw new BadRequestException("Invalid date format. Required: YYYY-MM-DD");
        }

        if (req.getPlan() != null) {
            c.setPackagePlan(req.getPlan());
        }
        if (req.getAmount() != null) {
            c.setPackageAmount(req.getAmount());
        }
        if (req.getDiscount() != null) {
            c.setPackageDiscount(req.getDiscount());
        }
        if (req.getGst() != null) {
            c.setPackageGst(req.getGst());
        }

        if (req.getPackageId() != null) {
            com.axog.crm.entity.SubscriptionPackage p = packageRepo.findById(req.getPackageId())
                    .orElseThrow(() -> new ResourceNotFoundException("Package", "id", req.getPackageId()));

            // Package district must be "ALL" or match the contractor's district
            if (!"ALL".equalsIgnoreCase(p.getDistrict()) && !p.getDistrict().equalsIgnoreCase(c.getDistrict())) {
                throw new BadRequestException("Package '" + p.getPackageName() + "' is for " + p.getDistrict()
                        + " but contractor is in " + c.getDistrict());
            }

            c.setCurrentPackage(p);
            if (req.getPlan() == null) {
                c.setPackagePlan(p.getPlanType());
            }
            if (req.getAmount() == null) {
                c.setPackageAmount(p.getPrice());
            }
        } else if (req.getPlan() == PackagePlan.FREE_5YEAR) {
            c.setCurrentPackage(null);
        }

        c.setSubscriptionStart(start);
        c.setSubscriptionExpiry(expiry);
        if (c.getStatus() == ContractorStatus.SUBSCRIPTION_EXPIRED) {
            if (!expiry.isBefore(LocalDate.now())) {
                c.setStatus(ContractorStatus.ACTIVE);
            }
        } else if (c.getStatus() == ContractorStatus.ACTIVE) {
            if (expiry.isBefore(LocalDate.now())) {
                c.setStatus(ContractorStatus.SUBSCRIPTION_EXPIRED);
            }
        }

        Contractor saved = contractorRepo.save(c);

        Subscription sub = new Subscription();
        sub.setContractor(saved);
        sub.setPlan(saved.getPackagePlan() != null ? saved.getPackagePlan() : (req.getPlan() != null ? req.getPlan() : PackagePlan.BASIC));
        sub.setAmount(saved.getPackageAmount() != null ? saved.getPackageAmount() : 0);
        sub.setDiscount(saved.getPackageDiscount() != null ? saved.getPackageDiscount() : 0.0);
        sub.setGst(saved.getPackageGst() != null ? saved.getPackageGst() : 0.0);
        if (saved.getCurrentPackage() != null) {
            sub.setSubscriptionPackage(saved.getCurrentPackage());
        }
        sub.setStartDate(start);
        sub.setExpiryDate(expiry);
        sub.setPaymentReference(req.getPaymentReference() != null ? req.getPaymentReference() : "Admin update");
        sub.setCreatedBy(currentUser());
        subRepo.save(sub);

        audit.log("SUBSCRIPTION_ACTIVATED", "CONTRACTOR", id,
                null, (saved.getPackagePlan() != null ? saved.getPackagePlan().name() : "PLAN") + " till " + expiry, null);

        return ContractorResponse.from(saved);
    }

    // â”€â”€ SUBSCRIPTION HISTORY â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public List<Map<String, Object>> getSubscriptionHistory(Long id) {
        Contractor c = findOrThrow(id);
        validateContractorViewAccess(c);
        return subRepo.findByContractorIdOrderByCreatedAtDesc(id)
                .stream().map(s -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", s.getId());
                    m.put("plan", s.getPlan());
                    m.put("amount", s.getAmount());
                    m.put("discount", s.getDiscount() != null ? s.getDiscount() : 0.0);
                    m.put("gst", s.getGst() != null ? s.getGst() : 0.0);
                    m.put("startDate", s.getStartDate());
                    m.put("expiry", s.getExpiryDate());
                    m.put("expiryDate", s.getExpiryDate());
                    m.put("ref", s.getPaymentReference());
                    m.put("createdBy", s.getCreatedBy());
                    m.put("createdAt", s.getCreatedAt());
                    return m;
                }).collect(Collectors.toList());
    }

    // â”€â”€ STATS â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public Map<String, Long> getStats() {
        Employee emp = empRepo.findByUsername(currentUser())
                .orElse(null);
        boolean all = emp == null || emp.getRole() == com.axog.crm.enums.Role.SUPER_ADMIN
                || "ALL".equalsIgnoreCase(emp.getAssignedDistricts());

        List<String> d = emp != null ? emp.getDistrictList() : Collections.singletonList("__NEVER_MATCH__");
        if (d.isEmpty())
            d = Collections.singletonList("__NEVER_MATCH__");

        Map<String, Long> m = new LinkedHashMap<>();
        m.put("total", contractorRepo.countByFilters(null, ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED, all, d));
        m.put("active", contractorRepo.countByFilters(ContractorStatus.ACTIVE, ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED, all, d));
        m.put("blocked", contractorRepo.countByFilters(ContractorStatus.BLOCKED, ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED, all, d));
        m.put("expired", contractorRepo.countByFilters(ContractorStatus.SUBSCRIPTION_EXPIRED, ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED, all, d));
        m.put("pending", contractorRepo.countByFilters(ContractorStatus.PENDING_APPROVAL, ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED, all, d));
        m.put("pendingToday", contractorRepo.countTodayByStatus(ContractorStatus.PENDING_APPROVAL, all, d));
        m.put("rejected", contractorRepo.countByFilters(ContractorStatus.DEACTIVATED, ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED, all, d));
        m.put("notRegistered", contractorRepo.countByFilters(ContractorStatus.NOT_REGISTERED, ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED, all, d));
        m.put("lazyProfile", contractorRepo.countByFilters(ContractorStatus.LAZY_PROFILE, ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED, all, d));
        return m;
    }

    // â”€â”€ helpers â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private Contractor findOrThrow(Long id) {
        return contractorRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contractor", "id", id));
    }

    private String blankNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private void checkFiveYearEligibility(Contractor c) {
        if (c.getTotalFinals() >= 3
                && c.getPackagePlan() != PackagePlan.FREE_5YEAR) {
            c.setPackagePlan(PackagePlan.FREE_5YEAR);
            c.setSubscriptionExpiry(LocalDate.now().plusYears(5));
            contractorRepo.save(c);
            audit.log("FREE_MEMBERSHIP_AUTO", "CONTRACTOR", c.getId(),
                    null, "FREE_5YEAR", "Auto-granted: 3 finals completed");
        }
    }

    private String saveFile(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        try {
            java.io.File dirFile = new java.io.File(uploadDir);
            if (!dirFile.exists()) {
                dirFile.mkdirs();
            }
            String fileName = java.util.UUID.randomUUID().toString() + "_" + file.getOriginalFilename().replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
            java.nio.file.Path path = java.nio.file.Paths.get(uploadDir, fileName);
            java.nio.file.Files.copy(file.getInputStream(), path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Transactional
    public ContractorResponse updateDocuments(Long id, MultipartFile aadhar, MultipartFile aadharBack, MultipartFile bill, MultipartFile profile) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());

        boolean updated = false;
        if (aadhar != null && !aadhar.isEmpty()) {
            c.setAadharImage(saveFile(aadhar));
            updated = true;
        }
        if (aadharBack != null && !aadharBack.isEmpty()) {
            c.setAadharBackImage(saveFile(aadharBack));
            updated = true;
        }
        if (bill != null && !bill.isEmpty()) {
            c.setElectricBillImage(saveFile(bill));
            updated = true;
        }
        if (profile != null && !profile.isEmpty()) {
            c.setProfileImage(saveFile(profile));
            updated = true;
        }

        if (updated) {
            c = contractorRepo.save(c);
            audit.log("CONTRACTOR_DOCS_UPDATED", "CONTRACTOR", id,
                    null, "Documents updated", null);
        }

        return ContractorResponse.from(c);
    }
    private void validateEnglishOnly(String... inputs) {
        if (inputs == null) return;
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

    private String cleanAndLimitDistricts(String val) {
        if (val == null || val.trim().isEmpty()) return null;
        String normalized = AddressSanitizer.normalizeDistrictsList(val);
        if (normalized == null || normalized.isEmpty()) return null;
        String[] parts = normalized.split(",");
        java.util.List<String> cleaned = java.util.Arrays.stream(parts)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(java.util.stream.Collectors.toList());
        if (cleaned.size() > 2) {
            throw new BadRequestException("You can select up to 2 service districts only.");
        }
        return String.join(",", cleaned);
    }
}
