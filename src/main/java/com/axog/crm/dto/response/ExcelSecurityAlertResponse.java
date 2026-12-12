package com.axog.crm.dto.response;

import com.axog.crm.entity.ExcelSecurityAlert;
import com.axog.crm.enums.ExcelExportType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExcelSecurityAlertResponse {

    private Long id;
    private Long exportRequestId;
    private String alertType;
    private String title;
    private String message;
    private String requestedByUsername;
    private String requestedByName;
    private String requestedByRole;
    private ExcelExportType exportType;
    private Integer recordCount;
    private LocalDateTime availableAt;
    private Boolean acknowledged;
    private String acknowledgedBy;
    private LocalDateTime acknowledgedAt;
    private Boolean whatsappSent;
    private String whatsappTargets;
    private LocalDateTime createdAt;

    public static ExcelSecurityAlertResponse from(ExcelSecurityAlert a) {
        ExcelSecurityAlertResponse r = new ExcelSecurityAlertResponse();
        r.id = a.getId();
        r.exportRequestId = a.getExportRequestId();
        r.alertType = a.getAlertType();
        r.title = a.getTitle();
        r.message = a.getMessage();
        r.requestedByUsername = a.getRequestedByUsername();
        r.requestedByName = a.getRequestedByName();
        r.requestedByRole = a.getRequestedByRole();
        r.exportType = a.getExportType();
        r.recordCount = a.getRecordCount();
        r.availableAt = a.getAvailableAt();
        r.acknowledged = Boolean.TRUE.equals(a.getAcknowledged());
        r.acknowledgedBy = a.getAcknowledgedBy();
        r.acknowledgedAt = a.getAcknowledgedAt();
        r.whatsappSent = Boolean.TRUE.equals(a.getWhatsappSent());
        r.whatsappTargets = a.getWhatsappTargets();
        r.createdAt = a.getCreatedAt();
        return r;
    }
}
