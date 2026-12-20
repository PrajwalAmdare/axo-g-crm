package com.axog.crm.entity;

import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorAction;
import com.axog.crm.enums.LeadStatus;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Data
@Entity
@Table(name = "leads", indexes = {
    @Index(name = "idx_leads_work_date", columnList = "work_date")
})
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(nullable = false, length = 10, unique = true)
    private String mobile;

    @Column(name = "alternative_mobile", length = 10)
    private String alternativeMobile;

    @Column(nullable = false)
    private String address;

    @Column(length = 6)
    private String pincode;

    private String district;

    private String state;

    @Column(name = "construction_work")
    private String constructionWork;

    private String budget;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeadStatus status = LeadStatus.HOT;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_status")
    private AssignmentStatus assignmentStatus = AssignmentStatus.UNASSIGNED;

    @Enumerated(EnumType.STRING)
    @Column(name = "last_contractor_action")
    private ContractorAction lastContractorAction;

    @Column(name = "last_contractor_note", columnDefinition = "TEXT")
    private String lastContractorNote;

    @Column(name = "work_area")
    private String workArea;

    @Column(name = "work_date")
    private String workDate;

    @Column(name = "follow_up_date")
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate followUpDate;

    @Column(columnDefinition = "TEXT")
    private String note;

    private String area;

    private String source = "MANUAL";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_employee_id")
    private Employee assignedEmployee;

    @Column(name = "created_by")
    private String createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(precision = 10, scale = 7)
    private java.math.BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private java.math.BigDecimal longitude;
}
