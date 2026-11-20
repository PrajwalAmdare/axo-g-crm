package com.axog.crm.entity;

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
@Table(name = "profile_history")
public class ProfileHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contractor_id", nullable = false)
    private Long contractorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contractor_id", insertable = false, updatable = false)
    private Contractor contractor;

    @Column(name = "profile_edit_request_id")
    private Long profileEditRequestId;

    @Column(name = "profile_snapshot", columnDefinition = "LONGTEXT", nullable = false)
    private String profileSnapshot;

    @Column(name = "changed_by", nullable = false)
    private String changedBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
