package com.axog.crm.dto.response;

import com.axog.crm.entity.AuditLog;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditLogResponse {

    private Long id;
    private String action;
    private String entityType;
    private Long entityId;
    private String oldValue;
    private String newValue;
    private String performedBy;
    private String note;
    private LocalDateTime createdAt;

    private String performedByName;
    private String adminName;
    private String contractorName;
    private String entityName;

    public static AuditLogResponse from(AuditLog log) {
        AuditLogResponse r = new AuditLogResponse();
        r.setId(log.getId());
        r.setAction(log.getAction());
        r.setEntityType(log.getEntityType());
        r.setEntityId(log.getEntityId());
        r.setOldValue(log.getOldValue());
        r.setNewValue(log.getNewValue());
        r.setPerformedBy(log.getPerformedBy());
        r.setNote(log.getNote());
        r.setCreatedAt(log.getCreatedAt());
        return r;
    }
}
