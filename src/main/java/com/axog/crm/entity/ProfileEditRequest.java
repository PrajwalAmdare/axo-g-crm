package com.axog.crm.entity;

import com.axog.crm.enums.ProfileEditStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "profile_edit_request")
public class ProfileEditRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contractor_id", nullable = false)
    private Long contractorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contractor_id", insertable = false, updatable = false)
    private Contractor contractor;

    @Column(name = "old_data", columnDefinition = "LONGTEXT", nullable = false)
    private String oldData;

    @Column(name = "new_data", columnDefinition = "LONGTEXT", nullable = false)
    private String newData;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    @Builder.Default
    private ProfileEditStatus status = ProfileEditStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "reviewed_by")
    private String reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;
}
