package com.axog.crm.entity;

import com.axog.crm.enums.ExcelExportType;
import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Permanent, non-deletable security reminder message sent to Superadmin whenever
 * an Excel sheet download is requested, downloaded, or blocked.
 */
@Data
@Entity
@Table(name = "excel_security_alerts", indexes = {
        @Index(name = "idx_excel_alert_created_at", columnList = "created_at"),
        @Index(name = "idx_excel_alert_ack", columnList = "acknowledged")
})
public class ExcelSecurityAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "export_request_id", nullable = false)
    private Long exportRequestId;

    @Column(name = "alert_type", nullable = false, length = 50)
    private String alertType; // DOWNLOAD_REQUESTED, DOWNLOAD_COMPLETED, REQUEST_REJECTED

    @Column(nullable = false, length = 220)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "requested_by_username", nullable = false, length = 100)
    private String requestedByUsername;

    @Column(name = "requested_by_name", length = 150)
    private String requestedByName;

    @Column(name = "requested_by_role", length = 40)
    private String requestedByRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "export_type", nullable = false, length = 30)
    private ExcelExportType exportType;

    @Column(name = "record_count")
    private Integer recordCount = 0;

    @Column(name = "available_at")
    private LocalDateTime availableAt;

    @Column(nullable = false)
    private Boolean acknowledged = false;

    @Column(name = "acknowledged_by", length = 100)
    private String acknowledgedBy;

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "whatsapp_sent", nullable = false)
    private Boolean whatsappSent = false;

    @Column(name = "whatsapp_targets", length = 300)
    private String whatsappTargets;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.acknowledged == null) {
            this.acknowledged = false;
        }
        if (this.whatsappSent == null) {
            this.whatsappSent = false;
        }
    }

    @PreRemove
    protected void preventDelete() {
        throw new IllegalStateException("Superadmin Excel security reminder messages cannot be deleted.");
    }
}
