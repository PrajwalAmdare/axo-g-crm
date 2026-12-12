package com.axog.crm.dto.response;

import com.axog.crm.entity.ExcelExportRequest;
import com.axog.crm.enums.ExcelExportStatus;
import com.axog.crm.enums.ExcelExportType;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Data
public class ExcelExportRequestResponse {

    private Long id;
    private ExcelExportType exportType;
    private String exportVariant;
    private String requestedByUsername;
    private String requestedByName;
    private String requestedByRole;
    private String filterSummary;
    private Integer recordCount;
    private String status;
    private String effectiveStatus; // LOCKED, READY, DOWNLOADED, REJECTED, EXPIRED
    private boolean unlocked;
    private long remainingSeconds;
    private int delayMinutes;
    private LocalDateTime requestedAt;
    private LocalDateTime availableAt;
    private LocalDateTime expiresAt;
    private LocalDateTime downloadedAt;
    private Integer downloadCount;
    private String rejectedBy;
    private LocalDateTime rejectedAt;
    private String rejectionReason;
    private long availableAtEpochMs;
    private long serverNowEpochMs;

    public static ExcelExportRequestResponse from(ExcelExportRequest e, LocalDateTime now, int delayMinutes) {
        ExcelExportRequestResponse r = new ExcelExportRequestResponse();
        r.id = e.getId();
        r.exportType = e.getExportType();
        r.exportVariant = e.getExportVariant();
        r.requestedByUsername = e.getRequestedByUsername();
        r.requestedByName = e.getRequestedByName();
        r.requestedByRole = e.getRequestedByRole();
        r.filterSummary = e.getFilterSummary();
        r.recordCount = e.getRecordCount();
        r.status = e.getStatus() != null ? e.getStatus().name() : ExcelExportStatus.PENDING.name();
        r.delayMinutes = delayMinutes;
        r.requestedAt = e.getRequestedAt();
        r.availableAt = e.getAvailableAt();
        r.expiresAt = e.getExpiresAt();
        r.downloadedAt = e.getDownloadedAt();
        r.downloadCount = e.getDownloadCount() != null ? e.getDownloadCount() : 0;
        r.rejectedBy = e.getRejectedBy();
        r.rejectedAt = e.getRejectedAt();
        r.rejectionReason = e.getRejectionReason();

        ZoneId zone = ZoneId.systemDefault();
        r.serverNowEpochMs = now.atZone(zone).toInstant().toEpochMilli();
        r.availableAtEpochMs = e.getAvailableAt() != null
                ? e.getAvailableAt().atZone(zone).toInstant().toEpochMilli()
                : r.serverNowEpochMs;

        boolean rejected = e.getStatus() == ExcelExportStatus.REJECTED;
        boolean expired = e.getExpiresAt() != null && now.isAfter(e.getExpiresAt());
        boolean timerDone = e.getAvailableAt() != null && !now.isBefore(e.getAvailableAt());

        if (rejected) {
            r.effectiveStatus = "REJECTED";
            r.unlocked = false;
            r.remainingSeconds = 0L;
        } else if (expired) {
            r.effectiveStatus = e.getStatus() == ExcelExportStatus.DOWNLOADED ? "DOWNLOADED" : "EXPIRED";
            r.unlocked = false;
            r.remainingSeconds = 0L;
        } else if (!timerDone) {
            r.effectiveStatus = "LOCKED";
            r.unlocked = false;
            r.remainingSeconds = Math.max(0L, ChronoUnit.SECONDS.between(now, e.getAvailableAt()));
        } else if (e.getStatus() == ExcelExportStatus.DOWNLOADED) {
            r.effectiveStatus = "DOWNLOADED";
            r.unlocked = true;
            r.remainingSeconds = 0L;
        } else {
            r.effectiveStatus = "READY";
            r.unlocked = true;
            r.remainingSeconds = 0L;
        }
        return r;
    }
}
