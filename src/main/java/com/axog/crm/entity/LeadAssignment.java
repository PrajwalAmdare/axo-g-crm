package com.axog.crm.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorAction;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "lead_assignments")
public class LeadAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contractor_id", nullable = false)
    private Contractor contractor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status = AssignmentStatus.SEND;

    @Column(name = "phone_revealed")
    private Boolean phoneRevealed = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "contractor_action")
    private ContractorAction contractorAction;

    @Column(name = "contractor_note", columnDefinition = "TEXT")
    private String contractorNote;

    @Column(name = "seen_at")
    private LocalDateTime seenAt;

    @Column(name = "is_viewed", nullable = false, columnDefinition = "boolean default false")
    private Boolean isViewed = false;

    @Column(name = "opened_at")
    private LocalDateTime openedAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    public Boolean getIsViewed() {
        return isViewed != null ? isViewed : false;
    }

    public void setIsViewed(Boolean isViewed) {
        this.isViewed = isViewed != null ? isViewed : false;
    }

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "assigned_by")
    private String assignedBy;

    @Column(name = "priority", nullable = false, columnDefinition = "int default 0")
    private Integer priority = 0;

    @Column(name = "is_interested")
    private Boolean isInterested = false;

    @Column(name = "interested_marked_by_admin")
    private String interestedMarkedByAdmin;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

}
