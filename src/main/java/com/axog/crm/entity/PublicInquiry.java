package com.axog.crm.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "public_inquiries")
public class PublicInquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(nullable = false, length = 10)
    private String mobile;

    @Column(nullable = false, length = 6)
    private String pincode;

    private String district;
    private String state;
    private String city;
    @Column(name = "work_area")
    private String workArea;

    @Column(name = "construction_work")
    private String constructionWork;

    private String budget;

    @Column(columnDefinition = "TEXT")
    private String message;

    // OTP verification
    @Column(name = "otp_verified")
    private Boolean otpVerified = false;

    // Linked to CRM lead once processed
    @Column(name = "crm_lead_id")
    private Long crmLeadId;

    // PENDING | CONVERTED | SPAM
    @Column(nullable = false)
    private String status = "PENDING";

    @Column(name = "source_page")
    private String sourcePage; // which page on website

    @Column(name = "source_url")
    private String sourceUrl;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
