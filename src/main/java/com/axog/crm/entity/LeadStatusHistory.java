package com.axog.crm.entity;

import com.axog.crm.enums.LeadStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "lead_status_history", indexes = {
    @Index(name = "idx_lsh_lead_changed", columnList = "lead_id, changed_at"),
    @Index(name = "idx_lsh_changed_at", columnList = "changed_at")
})
public class LeadStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id", nullable = false)
    @JsonIgnore
    private Lead lead;

    @com.fasterxml.jackson.annotation.JsonProperty("leadId")
    public Long getHistoryLeadId() {
        return lead != null ? lead.getId() : null;
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status")
    private LeadStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false)
    private LeadStatus toStatus;

    private String note;

    @Column(name = "changed_by")
    private String changedBy;

    @CreationTimestamp
    @Column(name = "changed_at")
    private LocalDateTime changedAt;

    @Column(name = "reminder_cleared")
    private Boolean reminderCleared = false;
}
