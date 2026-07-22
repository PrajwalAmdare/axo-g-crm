package com.axog.crm.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "lead_messages")
public class LeadMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private LeadAssignment assignment;

    @Column(nullable = false)
    private String senderType; // "ADMIN" or "CONTRACTOR"

    private Long senderId; // Admin ID or Contractor ID

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    private String status; // "SENT", "DELIVERED", "READ"

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
