package com.axog.crm.entity;

import com.axog.crm.enums.ExcelExportStatus;
import com.axog.crm.enums.ExcelExportType;
import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents an admin/superadmin request to export customer/contractor data to Excel.
 * Every export request is locked for at least 30 minutes before download is permitted
 * and cannot be deleted for security traceability.
 */
@Data
@Entity
@Table(name = "excel_export_requests", indexes = {
        @Index(name = "idx_excel_req_user_status", columnList = "requested_by_username, status"),
        @Index(name = "idx_excel_req_requested_at", columnList = "requested_at")
})
public class ExcelExportRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "export_type", nullable = false, length = 30)
    private ExcelExportType exportType;

    @Column(name = "export_variant", length = 30)
    private String exportVariant = "DEFAULT";

    @Column(name = "requested_by_username", nullable = false, length = 100)
    private String requestedByUsername;

    @Column(name = "requested_by_name", length = 150)
    private String requestedByName;

    @Column(name = "requested_by_role", length = 40)
    private String requestedByRole;

    @Column(name = "filter_params_json", columnDefinition = "TEXT")
    private String filterParamsJson;

    @Column(name = "filter_summary", length = 500)
    private String filterSummary;

    @Column(name = "record_count")
    private Integer recordCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ExcelExportStatus status = ExcelExportStatus.PENDING;

    @Column(name = "requested_at", nullable = false, updatable = false)
    private LocalDateTime requestedAt;

    @Column(name = "available_at", nullable = false)
    private LocalDateTime availableAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "downloaded_at")
    private LocalDateTime downloadedAt;

    @Column(name = "download_count", nullable = false)
    private Integer downloadCount = 0;

    @Column(name = "rejected_by", length = 100)
    private String rejectedBy;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @PrePersist
    protected void onCreate() {
        if (this.requestedAt == null) {
            this.requestedAt = LocalDateTime.now();
        }
        if (this.availableAt == null) {
            this.availableAt = this.requestedAt.plusMinutes(30);
        }
        if (this.downloadCount == null) {
            this.downloadCount = 0;
        }
        if (this.status == null) {
            this.status = ExcelExportStatus.PENDING;
        }
    }

    @PreRemove
    protected void preventDelete() {
        throw new IllegalStateException("Excel export security requests cannot be deleted.");
    }
}
