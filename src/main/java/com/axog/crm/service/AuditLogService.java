package com.axog.crm.service;

import com.axog.crm.entity.AuditLog;
import com.axog.crm.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    @Autowired
    private AuditLogRepository repo;

    public void log(String action, String entityType, Long entityId,
            String oldValue, String newValue, String note) {

        String by = "SYSTEM";
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            by = SecurityContextHolder.getContext().getAuthentication().getName();
        }
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        log.setPerformedBy(by);
        log.setNote(note);
        repo.save(log);
    }
}
