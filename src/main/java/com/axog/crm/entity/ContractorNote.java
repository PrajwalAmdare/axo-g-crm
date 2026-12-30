package com.axog.crm.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "contractor_notes")
public class ContractorNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "target_districts", columnDefinition = "TEXT")
    private String targetDistricts; // Comma separated or "ALL"

    @Column(name = "target_scope", length = 20)
    private String targetScope = "ALL"; // ALL | DISTRICTS

    @Column(name = "audience_type", length = 20)
    private String audienceType = "ALL"; // ALL | UNPAID

    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_employee_id")
    private Employee createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
