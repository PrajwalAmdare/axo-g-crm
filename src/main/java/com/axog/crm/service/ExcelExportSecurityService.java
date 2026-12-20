package com.axog.crm.service;

import com.axog.crm.dto.response.ExcelExportRequestResponse;
import com.axog.crm.dto.response.ExcelSecurityAlertResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.ExcelExportRequest;
import com.axog.crm.entity.ExcelSecurityAlert;
import com.axog.crm.enums.ExcelExportStatus;
import com.axog.crm.enums.ExcelExportType;
import com.axog.crm.enums.Role;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.exception.ExportLockedException;
import com.axog.crm.exception.ForbiddenException;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.ExcelExportRequestRepository;
import com.axog.crm.repository.ExcelSecurityAlertRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Enforces the mandatory 30-minute security delay on all CRM Excel exports,
 * dispatches permanent non-deletable Superadmin reminder messages (in-app,
 * audit log, and WhatsApp), and serves unlocked .xlsx downloads.
 */
@Service
public class ExcelExportSecurityService {

    private static final Logger log = LoggerFactory.getLogger(ExcelExportSecurityService.class);
    private static final DateTimeFormatter DISPLAY_DT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final ExcelExportRequestRepository requestRepo;
    private final ExcelSecurityAlertRepository alertRepo;
    private final EmployeeRepository employeeRepo;
    private final ContractorService contractorService;
    private final LeadService leadService;
    private final SettingsService settingsService;
    private final AdminNotificationService adminNotificationService;
    private final AuditLogService auditLogService;
    private final WhatsAppService whatsAppService;
    private final ObjectMapper objectMapper;

    public ExcelExportSecurityService(
            ExcelExportRequestRepository requestRepo,
            ExcelSecurityAlertRepository alertRepo,
            EmployeeRepository employeeRepo,
            ContractorService contractorService,
            LeadService leadService,
            SettingsService settingsService,
            AdminNotificationService adminNotificationService,
            AuditLogService auditLogService,
            WhatsAppService whatsAppService,
            ObjectMapper objectMapper) {
        this.requestRepo = requestRepo;
        this.alertRepo = alertRepo;
        this.employeeRepo = employeeRepo;
        this.contractorService = contractorService;
        this.leadService = leadService;
        this.settingsService = settingsService;
        this.adminNotificationService = adminNotificationService;
        this.auditLogService = auditLogService;
        this.whatsAppService = whatsAppService;
        this.objectMapper = objectMapper;
    }

    public static final class ExportDownloadResult {
        private final byte[] bytes;
        private final String filename;
        private final ExcelExportRequestResponse request;

        public ExportDownloadResult(byte[] bytes, String filename, ExcelExportRequestResponse request) {
            this.bytes = bytes;
            this.filename = filename;
            this.request = request;
        }

        public byte[] getBytes() { return bytes; }
        public String getFilename() { return filename; }
        public ExcelExportRequestResponse getRequest() { return request; }
    }

    // ───────────────── REQUEST CREATION (STARTS 30-MIN TIMER) ─────────────────

    @Transactional
    public ExcelExportRequestResponse requestExport(
            ExcelExportType exportType,
            String exportVariant,
            Map<String, String> rawFilters) {

        if (exportType == null) {
            throw new BadRequestException("exportType is required (CONTRACTORS or LEADS)");
        }

        AuthActor actor = resolveCurrentActor();
        if (exportType == ExcelExportType.LEADS && !actor.superAdmin) {
            throw new ForbiddenException("Only Superadmin can export Leads to Excel.");
        }

        String variant = normalizeVariant(exportType, exportVariant);
        Map<String, String> cleanFilters = normalizeFilters(exportType, variant, rawFilters);
        String canonicalJson = writeJson(cleanFilters);

        int matchCount = countMatches(exportType, variant, actor.employee, cleanFilters);
        LocalDateTime now = LocalDateTime.now();
        int delayMinutes = settingsService.getExcelDownloadDelayMinutes();

        // Reuse only an active, non-downloaded, non-expired PENDING request for the exact same user + filters
        Optional<ExcelExportRequest> existingOpt = requestRepo
                .findFirstByRequestedByUsernameAndExportTypeAndExportVariantAndFilterParamsJsonAndStatusOrderByRequestedAtDesc(
                        actor.username, exportType, variant, canonicalJson, ExcelExportStatus.PENDING);

        if (existingOpt.isPresent()) {
            ExcelExportRequest existing = existingOpt.get();
            boolean notExpired = existing.getExpiresAt() == null || !now.isAfter(existing.getExpiresAt());
            if (notExpired) {
                return ExcelExportRequestResponse.from(existing, now, delayMinutes);
            }
        }

        ExcelExportRequest req = new ExcelExportRequest();
        req.setExportType(exportType);
        req.setExportVariant(variant);
        req.setRequestedByUsername(actor.username);
        req.setRequestedByName(actor.displayName);
        req.setRequestedByRole(actor.roleLabel);
        req.setFilterParamsJson(canonicalJson);
        req.setFilterSummary(buildFilterSummary(exportType, variant, cleanFilters, matchCount));
        req.setRecordCount(matchCount);
        req.setStatus(ExcelExportStatus.PENDING);
        req.setRequestedAt(now);
        req.setAvailableAt(now.plusMinutes(delayMinutes));
        req.setExpiresAt(now.plusMinutes(delayMinutes).plusHours(24));
        req.setDownloadCount(0);

        ExcelExportRequest saved = requestRepo.saveAndFlush(req);
        dispatchSuperadminSecurityReminder(saved, delayMinutes);

        return ExcelExportRequestResponse.from(saved, now, delayMinutes);
    }

    // ───────────────── DIRECT CONTRACTOR EXPORT ENDPOINT BRIDGE ─────────────────

    @Transactional
    public ExportDownloadResult handleDirectContractorExport(
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate,
            Long requestId) {

        if (requestId != null) {
            return downloadExport(requestId);
        }

        Map<String, String> filters = new LinkedHashMap<>();
        putIfPresent(filters, "search", search);
        putIfPresent(filters, "state", stateName);
        putIfPresent(filters, "district", district);
        putIfPresent(filters, "status", status);
        putIfPresent(filters, "work", work);
        if (hasInterested != null && hasInterested) {
            filters.put("hasInterested", "true");
        }
        putIfPresent(filters, "fromDate", fromDate);
        putIfPresent(filters, "toDate", toDate);

        ExcelExportRequestResponse reqRes = requestExport(ExcelExportType.CONTRACTORS, "DEFAULT", filters);
        if (!reqRes.isUnlocked()) {
            throw new ExportLockedException(
                    buildLockedMessage(reqRes),
                    reqRes);
        }
        return downloadExport(reqRes.getId());
    }

    @Transactional
    public ExportDownloadResult handleDirectContractorEmailsExport(
            String search, String stateName, String district, String status,
            String work, Boolean hasInterested, String fromDate, String toDate,
            boolean uniqueOnly, Long requestId) {

        if (requestId != null) {
            return downloadExport(requestId);
        }

        Map<String, String> filters = new LinkedHashMap<>();
        putIfPresent(filters, "search", search);
        putIfPresent(filters, "state", stateName);
        putIfPresent(filters, "district", district);
        putIfPresent(filters, "status", status);
        putIfPresent(filters, "work", work);
        if (hasInterested != null && hasInterested) {
            filters.put("hasInterested", "true");
        }
        putIfPresent(filters, "fromDate", fromDate);
        putIfPresent(filters, "toDate", toDate);
        filters.put("uniqueOnly", uniqueOnly ? "true" : "false");

        ExcelExportRequestResponse reqRes = requestExport(ExcelExportType.CONTRACTORS, "EMAILS", filters);
        if (!reqRes.isUnlocked()) {
            throw new ExportLockedException(
                    buildLockedMessage(reqRes),
                    reqRes);
        }
        return downloadExport(reqRes.getId());
    }

    // ───────────────── DOWNLOAD (ONLY ALLOWED AFTER 30 MIN) ─────────────────

    @Transactional(noRollbackFor = ExportLockedException.class)
    public ExportDownloadResult downloadExport(Long requestId) {
        ExcelExportRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("ExcelExportRequest", "id", requestId));

        AuthActor actor = resolveCurrentActor();
        boolean isOwner = actor.username.equalsIgnoreCase(req.getRequestedByUsername());
        if (!isOwner && !actor.superAdmin) {
            throw new ForbiddenException("Access denied to download another user's Excel export request.");
        }

        if (req.getStatus() == ExcelExportStatus.REJECTED) {
            throw new ForbiddenException("This Excel download request was blocked by Superadmin.");
        }

        LocalDateTime now = LocalDateTime.now();
        int delayMinutes = settingsService.getExcelDownloadDelayMinutes();
        ExcelExportRequestResponse snapshot = ExcelExportRequestResponse.from(req, now, delayMinutes);

        if (now.isBefore(req.getAvailableAt())) {
            throw new ExportLockedException(buildLockedMessage(snapshot), snapshot);
        }

        if (req.getExpiresAt() != null && now.isAfter(req.getExpiresAt())) {
            throw new BadRequestException("This Excel export request has expired. Please request a new export.");
        }

        Employee requesterEmp = employeeRepo.findByUsername(req.getRequestedByUsername()).orElse(actor.employee);
        Map<String, String> filters = readJson(req.getFilterParamsJson());

        byte[] bytes = generateWorkbookBytes(req.getExportType(), req.getExportVariant(), requesterEmp, filters);

        if (req.getDownloadedAt() == null) {
            req.setDownloadedAt(now);
        }
        req.setDownloadCount((req.getDownloadCount() != null ? req.getDownloadCount() : 0) + 1);
        req.setStatus(ExcelExportStatus.DOWNLOADED);
        ExcelExportRequest saved = requestRepo.saveAndFlush(req);

        recordDownloadCompletedAlert(saved, actor);

        String filename = buildDownloadFilename(saved, filters);
        return new ExportDownloadResult(bytes, filename, ExcelExportRequestResponse.from(saved, now, delayMinutes));
    }

    // ───────────────── SUPERADMIN BLOCK / REJECT PENDING REQUEST ─────────────────

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Transactional
    public ExcelExportRequestResponse rejectRequest(Long requestId, String reason) {
        ExcelExportRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("ExcelExportRequest", "id", requestId));

        if (req.getStatus() == ExcelExportStatus.REJECTED) {
            throw new BadRequestException("Export request #" + requestId + " is already rejected.");
        }
        if (req.getStatus() == ExcelExportStatus.DOWNLOADED) {
            throw new BadRequestException("Export request #" + requestId + " has already been downloaded and cannot be blocked.");
        }

        AuthActor actor = resolveCurrentActor();
        LocalDateTime now = LocalDateTime.now();
        String cleanReason = (reason != null && !reason.trim().isEmpty())
                ? reason.trim()
                : "Blocked by Superadmin for data security.";

        req.setStatus(ExcelExportStatus.REJECTED);
        req.setRejectedBy(actor.username);
        req.setRejectedAt(now);
        req.setRejectionReason(cleanReason);
        ExcelExportRequest saved = requestRepo.saveAndFlush(req);

        ExcelSecurityAlert alert = new ExcelSecurityAlert();
        alert.setExportRequestId(saved.getId());
        alert.setAlertType("REQUEST_REJECTED");
        alert.setTitle("Excel Download Blocked (#" + saved.getId() + ")");
        alert.setMessage(String.format(
                "Superadmin %s blocked %s Excel request #%d (originally requested by %s). Reason: %s",
                actor.displayName, saved.getExportType().name(), saved.getId(),
                saved.getRequestedByUsername(), cleanReason));
        alert.setRequestedByUsername(saved.getRequestedByUsername());
        alert.setRequestedByName(saved.getRequestedByName());
        alert.setRequestedByRole(saved.getRequestedByRole());
        alert.setExportType(saved.getExportType());
        alert.setRecordCount(saved.getRecordCount());
        alert.setAvailableAt(saved.getAvailableAt());
        alert.setAcknowledged(false);
        alert.setWhatsappSent(false);
        alertRepo.save(alert);

        auditLogService.log(
                "EXCEL_EXPORT_REJECTED",
                "EXCEL_EXPORT",
                saved.getId(),
                ExcelExportStatus.PENDING.name(),
                ExcelExportStatus.REJECTED.name(),
                cleanReason);

        return ExcelExportRequestResponse.from(saved, now, settingsService.getExcelDownloadDelayMinutes());
    }

    // ───────────────── QUERIES & REMINDER CENTER ─────────────────

    @Transactional(readOnly = true)
    public PagedResponse<ExcelExportRequestResponse> listRequests(String statusFilter, int page, int size) {
        AuthActor actor = resolveCurrentActor();
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        PageRequest pageable = PageRequest.of(safePage, safeSize);

        ExcelExportStatus parsedStatus = null;
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            try {
                parsedStatus = ExcelExportStatus.valueOf(statusFilter.trim().toUpperCase());
            } catch (IllegalArgumentException ignored) {
            }
        }

        Page<ExcelExportRequest> pg;
        if (actor.superAdmin) {
            pg = (parsedStatus != null)
                    ? requestRepo.findByStatusOrderByRequestedAtDesc(parsedStatus, pageable)
                    : requestRepo.findAllByOrderByRequestedAtDesc(pageable);
        } else {
            pg = (parsedStatus != null)
                    ? requestRepo.findByRequestedByUsernameAndStatusOrderByRequestedAtDesc(actor.username, parsedStatus, pageable)
                    : requestRepo.findByRequestedByUsernameOrderByRequestedAtDesc(actor.username, pageable);
        }

        LocalDateTime now = LocalDateTime.now();
        int delayMinutes = settingsService.getExcelDownloadDelayMinutes();
        return PagedResponse.from(pg.map(e -> ExcelExportRequestResponse.from(e, now, delayMinutes)));
    }

    @Transactional(readOnly = true)
    public ExcelExportRequestResponse getRequestById(Long requestId) {
        ExcelExportRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("ExcelExportRequest", "id", requestId));
        AuthActor actor = resolveCurrentActor();
        if (!actor.superAdmin && !actor.username.equalsIgnoreCase(req.getRequestedByUsername())) {
            throw new ForbiddenException("Access denied to view another user's Excel export request.");
        }
        return ExcelExportRequestResponse.from(req, LocalDateTime.now(), settingsService.getExcelDownloadDelayMinutes());
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Transactional(readOnly = true)
    public PagedResponse<ExcelSecurityAlertResponse> listAlerts(int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        Page<ExcelSecurityAlert> pg = alertRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(safePage, safeSize));
        return PagedResponse.from(pg.map(ExcelSecurityAlertResponse::from));
    }

    /**
     * Marks a reminder as acknowledged (read receipt) without ever deleting it.
     */
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Transactional
    public ExcelSecurityAlertResponse acknowledgeAlert(Long alertId) {
        ExcelSecurityAlert alert = alertRepo.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("ExcelSecurityAlert", "id", alertId));
        AuthActor actor = resolveCurrentActor();
        if (!Boolean.TRUE.equals(alert.getAcknowledged())) {
            alert.setAcknowledged(true);
            alert.setAcknowledgedBy(actor.username);
            alert.setAcknowledgedAt(LocalDateTime.now());
            alert = alertRepo.save(alert);
        }
        return ExcelSecurityAlertResponse.from(alert);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getSummary() {
        AuthActor actor = resolveCurrentActor();
        LocalDateTime now = LocalDateTime.now();
        int delayMinutes = settingsService.getExcelDownloadDelayMinutes();

        List<ExcelExportRequest> myPending = requestRepo
                .findByRequestedByUsernameAndStatusInOrderByRequestedAtDesc(
                        actor.username, Collections.singletonList(ExcelExportStatus.PENDING));

        long myLockedCount = 0;
        long myReadyCount = 0;
        ExcelExportRequestResponse latestActive = null;

        for (ExcelExportRequest req : myPending) {
            if (req.getExpiresAt() != null && now.isAfter(req.getExpiresAt())) {
                continue;
            }
            ExcelExportRequestResponse res = ExcelExportRequestResponse.from(req, now, delayMinutes);
            if ("LOCKED".equals(res.getEffectiveStatus())) {
                myLockedCount++;
                if (latestActive == null) latestActive = res;
            } else if ("READY".equals(res.getEffectiveStatus())) {
                myReadyCount++;
                if (latestActive == null) latestActive = res;
            }
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("delayMinutes", delayMinutes);
        summary.put("isSuperAdmin", actor.superAdmin);
        summary.put("myLockedCount", myLockedCount);
        summary.put("myReadyCount", myReadyCount);
        summary.put("latestActiveRequest", latestActive);

        if (actor.superAdmin) {
            long unreadAlerts = alertRepo.countByAcknowledgedFalse();
            List<ExcelSecurityAlertResponse> latestAlerts = alertRepo
                    .findTop10ByAcknowledgedFalseOrderByCreatedAtDesc()
                    .stream()
                    .map(ExcelSecurityAlertResponse::from)
                    .collect(Collectors.toList());
            long totalPendingAllUsers = requestRepo.countByStatus(ExcelExportStatus.PENDING);

            summary.put("unreadAlertsCount", unreadAlerts);
            summary.put("latestUnreadAlerts", latestAlerts);
            summary.put("totalPendingRequestsCount", totalPendingAllUsers);
        }

        return summary;
    }

    // ───────────────── INTERNAL HELPERS ─────────────────

    private void dispatchSuperadminSecurityReminder(ExcelExportRequest req, int delayMinutes) {
        String typeLabel = formatExportTypeLabel(req.getExportType(), req.getExportVariant());
        String title = String.format("Excel Download Alert: %s (#%d)", typeLabel, req.getId());
        String unlockText = req.getAvailableAt() != null ? req.getAvailableAt().format(DISPLAY_DT) : "30 mins";
        String body = String.format(
                "%s (%s / %s) requested %s Excel export (#%d, %d records). Filters: %s. Locked for %d minutes — unlocks at %s.",
                req.getRequestedByName(),
                req.getRequestedByUsername(),
                req.getRequestedByRole(),
                typeLabel,
                req.getId(),
                req.getRecordCount() != null ? req.getRecordCount() : 0,
                req.getFilterSummary(),
                delayMinutes,
                unlockText);

        WhatsAppDispatchResult wa = sendWhatsAppAlertsToSuperadmins(req, unlockText);

        ExcelSecurityAlert alert = new ExcelSecurityAlert();
        alert.setExportRequestId(req.getId());
        alert.setAlertType("DOWNLOAD_REQUESTED");
        alert.setTitle(title);
        alert.setMessage(body);
        alert.setRequestedByUsername(req.getRequestedByUsername());
        alert.setRequestedByName(req.getRequestedByName());
        alert.setRequestedByRole(req.getRequestedByRole());
        alert.setExportType(req.getExportType());
        alert.setRecordCount(req.getRecordCount());
        alert.setAvailableAt(req.getAvailableAt());
        alert.setAcknowledged(false);
        alert.setWhatsappSent(wa.sent);
        alert.setWhatsappTargets(wa.targets);
        alertRepo.save(alert);

        try {
            adminNotificationService.createNotification(title, trimTo(body, 490), "/admin/excel-security");
        } catch (Exception e) {
            log.warn("Failed to create AdminNotification mirror for export #{}: {}", req.getId(), e.getMessage());
        }

        try {
            auditLogService.log(
                    "EXCEL_EXPORT_REQUESTED",
                    "EXCEL_EXPORT",
                    req.getId(),
                    "LOCKED_" + delayMinutes + "_MIN",
                    "UNLOCKS_" + unlockText,
                    trimTo(body, 500));
        } catch (Exception e) {
            log.warn("Failed to write AuditLog for export request #{}: {}", req.getId(), e.getMessage());
        }
    }

    private void recordDownloadCompletedAlert(ExcelExportRequest req, AuthActor downloader) {
        String typeLabel = formatExportTypeLabel(req.getExportType(), req.getExportVariant());
        String title = String.format("Excel Sheet Downloaded: %s (#%d)", typeLabel, req.getId());
        String msg = String.format(
                "%s (%s) downloaded %s Excel export (#%d, %d records, download #%d) after completing the 30-min security timer.",
                downloader.displayName,
                downloader.username,
                typeLabel,
                req.getId(),
                req.getRecordCount() != null ? req.getRecordCount() : 0,
                req.getDownloadCount() != null ? req.getDownloadCount() : 1);

        ExcelSecurityAlert alert = new ExcelSecurityAlert();
        alert.setExportRequestId(req.getId());
        alert.setAlertType("DOWNLOAD_COMPLETED");
        alert.setTitle(title);
        alert.setMessage(msg);
        alert.setRequestedByUsername(downloader.username);
        alert.setRequestedByName(downloader.displayName);
        alert.setRequestedByRole(downloader.roleLabel);
        alert.setExportType(req.getExportType());
        alert.setRecordCount(req.getRecordCount());
        alert.setAvailableAt(req.getAvailableAt());
        alert.setAcknowledged(false);
        alert.setWhatsappSent(false);
        alertRepo.save(alert);

        try {
            auditLogService.log(
                    "EXCEL_EXPORT_DOWNLOADED",
                    "EXCEL_EXPORT",
                    req.getId(),
                    ExcelExportStatus.PENDING.name(),
                    ExcelExportStatus.DOWNLOADED.name(),
                    msg);
        } catch (Exception e) {
            log.warn("Failed to write download AuditLog for export #{}: {}", req.getId(), e.getMessage());
        }
    }

    private WhatsAppDispatchResult sendWhatsAppAlertsToSuperadmins(ExcelExportRequest req, String unlockText) {
        try {
            String configuredMobiles = settingsService.getConfig("excel_alert_whatsapp_mobile", "");
            List<String> targets = new ArrayList<>();
            Map<String, String> targetNames = new LinkedHashMap<>();

            if (configuredMobiles != null && !configuredMobiles.trim().isEmpty()) {
                for (String m : configuredMobiles.split(",")) {
                    String trimmed = m.trim();
                    if (!trimmed.isEmpty()) {
                        targets.add(trimmed);
                        targetNames.put(trimmed, "Super Admin");
                    }
                }
            } else {
                List<Employee> superAdmins = employeeRepo.findByRoleAndIsActiveTrue(Role.SUPER_ADMIN);
                for (Employee sa : superAdmins) {
                    if (sa.getMobile() != null && !sa.getMobile().trim().isEmpty()) {
                        String m = sa.getMobile().trim();
                        if (!targetNames.containsKey(m)) {
                            targets.add(m);
                            targetNames.put(m, sa.getName());
                        }
                    }
                }
            }

            if (targets.isEmpty()) {
                return new WhatsAppDispatchResult(false, "");
            }

            boolean anySent = false;
            for (String mob : targets) {
                boolean ok = whatsAppService.sendExcelDownloadSecurityAlert(
                        mob,
                        targetNames.get(mob),
                        req.getRequestedByName() + " (" + req.getRequestedByUsername() + ")",
                        formatExportTypeLabel(req.getExportType(), req.getExportVariant()),
                        req.getRecordCount() != null ? req.getRecordCount() : 0,
                        unlockText);
                if (ok) anySent = true;
            }
            return new WhatsAppDispatchResult(anySent, trimTo(String.join(", ", targets), 290));
        } catch (Exception e) {
            log.warn("WhatsApp alert dispatch failed non-fatally for export #{}: {}", req.getId(), e.getMessage());
            return new WhatsAppDispatchResult(false, "");
        }
    }

    private int countMatches(ExcelExportType type, String variant, Employee requester, Map<String, String> filters) {
        if (type == ExcelExportType.CONTRACTORS) {
            Boolean hasInterested = "true".equalsIgnoreCase(filters.get("hasInterested")) ? Boolean.TRUE : null;
            if ("EMAILS".equalsIgnoreCase(variant)) {
                boolean uniqueOnly = !"false".equalsIgnoreCase(filters.get("uniqueOnly"));
                return contractorService.countEmailsForExport(
                        requester,
                        filters.get("search"),
                        filters.get("state"),
                        filters.get("district"),
                        filters.get("status"),
                        filters.get("work"),
                        hasInterested,
                        filters.get("fromDate"),
                        filters.get("toDate"),
                        uniqueOnly);
            }
            return contractorService.countForExport(
                    requester,
                    filters.get("search"),
                    filters.get("state"),
                    filters.get("district"),
                    filters.get("status"),
                    filters.get("work"),
                    hasInterested,
                    filters.get("fromDate"),
                    filters.get("toDate"));
        }

        Long assignedTo = parseLongOrNull(filters.get("assignedTo"));
        return leadService.countForExport(
                requester,
                filters.get("status"),
                filters.get("assignStatus"),
                filters.get("district"),
                filters.get("stateName"),
                filters.get("work"),
                assignedTo,
                filters.get("fromDate"),
                filters.get("toDate"),
                filters.get("search"));
    }

    private byte[] generateWorkbookBytes(
            ExcelExportType type, String variant, Employee requester, Map<String, String> filters) {
        if (type == ExcelExportType.CONTRACTORS) {
            Boolean hasInterested = "true".equalsIgnoreCase(filters.get("hasInterested")) ? Boolean.TRUE : null;
            if ("EMAILS".equalsIgnoreCase(variant)) {
                boolean uniqueOnly = !"false".equalsIgnoreCase(filters.get("uniqueOnly"));
                return contractorService.exportEmailsExcelForEmployee(
                        requester,
                        filters.get("search"),
                        filters.get("state"),
                        filters.get("district"),
                        filters.get("status"),
                        filters.get("work"),
                        hasInterested,
                        filters.get("fromDate"),
                        filters.get("toDate"),
                        uniqueOnly);
            }
            return contractorService.exportExcelForEmployee(
                    requester,
                    filters.get("search"),
                    filters.get("state"),
                    filters.get("district"),
                    filters.get("status"),
                    filters.get("work"),
                    hasInterested,
                    filters.get("fromDate"),
                    filters.get("toDate"));
        }

        Long assignedTo = parseLongOrNull(filters.get("assignedTo"));
        String density = "IMP".equalsIgnoreCase(variant) ? "imp" : "full";
        return leadService.exportExcelForEmployee(
                requester,
                filters.get("status"),
                filters.get("assignStatus"),
                filters.get("district"),
                filters.get("stateName"),
                filters.get("work"),
                assignedTo,
                filters.get("fromDate"),
                filters.get("toDate"),
                filters.get("search"),
                density);
    }

    private String buildDownloadFilename(ExcelExportRequest req, Map<String, String> filters) {
        String dateStr = LocalDate.now().toString();
        if (req.getExportType() == ExcelExportType.CONTRACTORS) {
            if ("EMAILS".equalsIgnoreCase(req.getExportVariant())) {
                return "Contractor_Emails_" + dateStr + ".xlsx";
            }
            String rawStatus = filters.get("status");
            String statusSlug = (rawStatus != null && !rawStatus.trim().isEmpty())
                    ? rawStatus.trim().replaceAll("[^A-Za-z0-9_-]", "_")
                    : "ALL";
            return "contractors_" + statusSlug + "_" + dateStr + ".xlsx";
        }
        String densitySlug = "IMP".equalsIgnoreCase(req.getExportVariant()) ? "Basic" : "Full";
        return "Leads_Export_" + densitySlug + "_" + dateStr + ".xlsx";
    }

    private String formatExportTypeLabel(ExcelExportType type, String variant) {
        if (type == ExcelExportType.CONTRACTORS && "EMAILS".equalsIgnoreCase(variant)) {
            return "CONTRACTORS (EMAILS)";
        }
        return type != null ? type.name() : "";
    }

    private String normalizeVariant(ExcelExportType type, String rawVariant) {
        if (type == ExcelExportType.CONTRACTORS) {
            if (rawVariant != null && "emails".equalsIgnoreCase(rawVariant.trim())) {
                return "EMAILS";
            }
            return "DEFAULT";
        }
        if (rawVariant != null && ("imp".equalsIgnoreCase(rawVariant.trim()) || "basic".equalsIgnoreCase(rawVariant.trim()))) {
            return "IMP";
        }
        return "FULL";
    }

    private Map<String, String> normalizeFilters(ExcelExportType type, String variant, Map<String, String> rawFilters) {
        Map<String, String> clean = new TreeMap<>();
        if (rawFilters == null || rawFilters.isEmpty()) {
            if (type == ExcelExportType.CONTRACTORS && "EMAILS".equalsIgnoreCase(variant)) {
                clean.put("uniqueOnly", "true");
            }
            return clean;
        }
        if (type == ExcelExportType.CONTRACTORS) {
            String stateVal = firstNonBlank(rawFilters.get("stateName"), rawFilters.get("state"));
            putIfPresent(clean, "search", rawFilters.get("search"));
            putIfPresent(clean, "state", stateVal);
            putIfPresent(clean, "district", rawFilters.get("district"));
            putIfPresent(clean, "status", rawFilters.get("status"));
            putIfPresent(clean, "work", rawFilters.get("work"));
            if ("true".equalsIgnoreCase(rawFilters.get("hasInterested"))) {
                clean.put("hasInterested", "true");
            }
            putIfPresent(clean, "fromDate", rawFilters.get("fromDate"));
            putIfPresent(clean, "toDate", rawFilters.get("toDate"));
            if ("EMAILS".equalsIgnoreCase(variant)) {
                boolean uniqueOnly = !"false".equalsIgnoreCase(rawFilters.get("uniqueOnly"));
                clean.put("uniqueOnly", uniqueOnly ? "true" : "false");
            }
        } else {
            String stateVal = firstNonBlank(rawFilters.get("stateName"), rawFilters.get("state"));
            putIfPresent(clean, "status", rawFilters.get("status"));
            putIfPresent(clean, "assignStatus", rawFilters.get("assignStatus"));
            putIfPresent(clean, "stateName", stateVal);
            putIfPresent(clean, "district", rawFilters.get("district"));
            putIfPresent(clean, "work", rawFilters.get("work"));
            putIfPresent(clean, "assignedTo", rawFilters.get("assignedTo"));
            putIfPresent(clean, "fromDate", rawFilters.get("fromDate"));
            putIfPresent(clean, "toDate", rawFilters.get("toDate"));
            putIfPresent(clean, "search", rawFilters.get("search"));
        }
        return clean;
    }

    private String buildFilterSummary(ExcelExportType type, String variant, Map<String, String> filters, int count) {
        List<String> parts = new ArrayList<>();
        if (type == ExcelExportType.LEADS) {
            parts.add("IMP".equalsIgnoreCase(variant) ? "Columns: Basic" : "Columns: Full");
        } else if (type == ExcelExportType.CONTRACTORS && "EMAILS".equalsIgnoreCase(variant)) {
            parts.add("Sheet: Email List");
        }
        filters.forEach((k, v) -> parts.add(k + "=" + v));
        if (parts.isEmpty()) {
            parts.add("All Records");
        }
        parts.add(count + " records");
        return trimTo(String.join(" | ", parts), 490);
    }

    private String buildLockedMessage(ExcelExportRequestResponse req) {
        long mins = (req.getRemainingSeconds() + 59) / 60;
        return String.format(
                "Excel download locked for security (%d min remaining). A permanent reminder has been sent to Superadmin.",
                Math.max(1L, mins));
    }

    private AuthActor resolveCurrentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null && auth.getName() != null) ? auth.getName() : "anonymousUser";
        boolean roleSuperAdmin = auth != null && auth.getAuthorities() != null
                && auth.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a) || "SUPER_ADMIN".equals(a));

        Employee emp = employeeRepo.findByUsername(username).orElse(null);
        String displayName = emp != null && emp.getName() != null ? emp.getName() : username;
        String roleLabel = emp != null && emp.getRole() != null
                ? emp.getRole().name()
                : (roleSuperAdmin ? Role.SUPER_ADMIN.name() : Role.ADMIN.name());
        boolean isSuper = roleSuperAdmin || (emp != null && emp.isSuperAdmin());
        return new AuthActor(emp, username, displayName, roleLabel, isSuper);
    }

    private String writeJson(Map<String, String> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            return "{}";
        }
    }

    private Map<String, String> readJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private static void putIfPresent(Map<String, String> map, String key, String val) {
        if (val != null && !val.trim().isEmpty()) {
            map.put(key, val.trim());
        }
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.trim().isEmpty()) return a.trim();
        if (b != null && !b.trim().isEmpty()) return b.trim();
        return null;
    }

    private static Long parseLongOrNull(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            return Long.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String trimTo(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : s.substring(0, maxLen);
    }

    private static final class AuthActor {
        final Employee employee;
        final String username;
        final String displayName;
        final String roleLabel;
        final boolean superAdmin;

        AuthActor(Employee employee, String username, String displayName, String roleLabel, boolean superAdmin) {
            this.employee = employee;
            this.username = username;
            this.displayName = displayName;
            this.roleLabel = roleLabel;
            this.superAdmin = superAdmin;
        }
    }

    private static final class WhatsAppDispatchResult {
        final boolean sent;
        final String targets;

        WhatsAppDispatchResult(boolean sent, String targets) {
            this.sent = sent;
            this.targets = targets;
        }
    }
}
