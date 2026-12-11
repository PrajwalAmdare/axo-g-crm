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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

    // â”€â”€ LIST â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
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

        Page<Contractor> pg = fetchFilteredContractors(
                search, stateName, district, status, work, hasInterested, fromDate, toDate,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));

        return PagedResponse.from(pg.map(c -> {
            ContractorResponse res = ContractorResponse.from(c);
            populatePerformanceMetrics(res);
            return res;
        }));
    }

    /**
     * Generates an Excel (.xlsx) workbook containing all contractors matching the active filters.
     */
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public byte[] exportExcel(
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate) {

        List<Contractor> contractors = fetchFilteredContractors(
                search, stateName, district, status, work, hasInterested, fromDate, toDate,
                PageRequest.of(0, 100000, Sort.by("createdAt").descending())).getContent();

        if (contractors.isEmpty()) {
            throw new BadRequestException("No contractors found for selected filters");
        }

        String[] headers = {
                "ID", "Registered Date", "Contractor Name", "Firm Name", "Mobile", "Alt Mobile",
                "Email", "State", "District", "Pincode", "Area", "Home Address", "Office Address",
                "Work Categories", "Working Pattern", "Experience (Years)", "Grade",
                "Service Districts", "Service Pincodes", "Subscription Plan", "Package Name",
                "Package Amount", "Discount", "GST (%)", "Subscription Start", "Subscription Expiry",
                "Subscription Active", "Status", "Reason", "Assigned Leads", "Accepted Leads",
                "Hot Leads", "Warm Leads", "Interested Leads", "Cold Leads", "Site Finals",
                "Lazy Profile", "GST Number", "Registered By"
        };

        DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        DateTimeFormatter dFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Contractors");
            sheet.createFreezePane(0, 1);

            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.INDIGO.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Contractor c : contractors) {
                ContractorResponse r = ContractorResponse.from(c);
                Row row = sheet.createRow(rowIdx++);
                String reason = r.getStatus() == ContractorStatus.BLOCKED
                        ? str(r.getBlockReason())
                        : str(r.getRejectionReason());
                String pkgName = (r.getPackageName() != null && !r.getPackageName().trim().isEmpty())
                        ? r.getPackageName()
                        : (r.getPackagePlan() != null ? r.getPackagePlan().name() : "");

                Object[] vals = {
                        r.getId(),
                        r.getCreatedAt() != null ? r.getCreatedAt().format(dtFmt) : "",
                        str(r.getContractorName()),
                        str(r.getFirmName()),
                        str(r.getMobile()),
                        str(r.getAltMobile()),
                        str(r.getEmail()),
                        str(r.getState()),
                        str(r.getDistrict()),
                        str(r.getPincode()),
                        str(r.getArea()),
                        str(r.getHomeAddress()),
                        str(r.getOfficeAddress()),
                        str(r.getWorkCategories()),
                        str(r.getWorkingPattern()),
                        r.getExperienceYears() != null ? r.getExperienceYears() : 0,
                        r.getGrade() != null ? r.getGrade() : 0,
                        str(r.getServiceDistricts()),
                        str(r.getServicePincodes()),
                        r.getPackagePlan() != null ? r.getPackagePlan().name() : "",
                        pkgName,
                        r.getPackageAmount() != null ? r.getPackageAmount() : 0,
                        r.getPackageDiscount() != null ? r.getPackageDiscount() : 0.0,
                        r.getPackageGst() != null ? r.getPackageGst() : 0.0,
                        r.getSubscriptionStart() != null ? r.getSubscriptionStart().format(dFmt) : "",
                        r.getSubscriptionExpiry() != null ? r.getSubscriptionExpiry().format(dFmt) : "",
                        r.isSubscriptionActive() ? "Active" : "Inactive",
                        r.getStatus() != null ? r.getStatus().name() : "",
                        reason,
                        r.getAssignedCount() != null ? r.getAssignedCount() : 0L,
                        r.getAcceptedCount() != null ? r.getAcceptedCount() : 0L,
                        r.getHotLeadsCount() != null ? r.getHotLeadsCount() : 0L,
                        r.getWarmLeadsCount() != null ? r.getWarmLeadsCount() : 0L,
                        r.getTotalInterestedLeads() != null ? r.getTotalInterestedLeads() : 0,
                        r.getColdLeadsCount() != null ? r.getColdLeadsCount() : 0L,
                        r.getTotalFinals() != null ? r.getTotalFinals() : 0,
                        Boolean.TRUE.equals(r.getIsLazy()) ? "Yes" : "No",
                        str(r.getGstNumber()),
                        str(r.getRegisteredBy())
                };

                for (int col = 0; col < vals.length; col++) {
                    Cell cell = row.createCell(col);
                    Object v = vals[col];
                    if (v instanceof Number) {
                        cell.setCellValue(((Number) v).doubleValue());
                    } else {
                        cell.setCellValue(v != null ? String.valueOf(v) : "");
                    }
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                int maxW = Math.min(sheet.getColumnWidth(i) + 512, 12000);
                sheet.setColumnWidth(i, maxW);
            }

            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate contractors Excel file", e);
        }
    }

    private String str(String s) {
        return s != null ? s : "";
    }

    private Page<Contractor> fetchFilteredContractors(
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate,
            org.springframework.data.domain.Pageable pageable) {

        ContractorStatus statusEnum = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = ContractorStatus.valueOf(status);
            } catch (IllegalArgumentException ignored) {
            }
        }

        Employee emp = empRepo.findByUsername(currentUser())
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
            if (!dList.contains(district.trim())) {
                throw new BadRequestException("You are not assigned to the district: " + district);
            }
        }

        java.time.LocalDateTime start = null;
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            try {
                start = LocalDate.parse(fromDate).atStartOfDay();
            } catch (Exception e) {
            }
        }

        java.time.LocalDateTime end = null;
        if (toDate != null && !toDate.trim().isEmpty()) {
            try {
                end = LocalDate.parse(toDate).atTime(23, 59, 59);
            } catch (Exception e) {
            }
        }

        return contractorRepo.findWithFilters(
                blankNull(search), blankNull(stateName), blankNull(district), statusEnum,
                ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED,
                blankNull(work), hasInterested, start, end, allDistricts, dList,
                pageable);
    }

    // â”€â”€ GET BY ID â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ContractorResponse getById(Long id) {
        Contractor c = findOrThrow(id);
        validateDistrictAccess(c.getDistrict());
        ContractorResponse res = ContractorResponse.from(c);
        populatePerformanceMetrics(res);
        return res;
    }

    private void populatePerformanceMetrics(ContractorResponse res) {
        Long id = res.getId();
        res.setAssignedCount(assignRepo.countByContractorId(id));
        res.setAcceptedCount(assignRepo.countByContractorIdAndStatus(id, AssignmentStatus.ACCEPTED));

        List<Object[]> leadStatusCounts = assignRepo.countByContractorIdGroupedByLeadStatus(id);
        res.setHotLeadsCount(0L);
        res.setWarmLeadsCount(0L);
        res.setColdLeadsCount(0L);

        for (Object[] row : leadStatusCounts) {
            String status = String.valueOf(row[0]);
            long count = ((Number) row[1]).longValue();
            if ("HOT".equals(status))
                res.setHotLeadsCount(count);
            else if ("WARM".equals(status))
                res.setWarmLeadsCount(count);
            else if ("COLD".equals(status))
                res.setColdLeadsCount(count);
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
            c.setArea(AddressSanitizer.deduplicateCityDistrict(req.getArea().trim(), c.getDistrict()));
            locationChanged = true;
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
        validateDistrictAccess(c.getDistrict());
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
