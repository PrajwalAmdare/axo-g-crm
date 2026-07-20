package com.axog.crm.entity;

import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.RegistrationStatus;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "contractors")
public class Contractor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contractor_name", nullable = false)
    private String contractorName;

    @Column(name = "firm_name")
    private String firmName;

    @Column(nullable = false, length = 10)
    private String mobile;

    @Column(name = "alt_mobile",nullable = false, unique = true, length = 10)
    private String altMobile;

    private String email;

    // Address
    @Column(name = "home_address", columnDefinition = "TEXT")
    private String homeAddress;

    @Column(name = "office_address", columnDefinition = "TEXT")
    private String officeAddress;

    @Column(name = "landmark")
    private String landmark;

    @Column(nullable = false, length = 6)
    private String pincode;

    @Column(nullable = false)
    private String district;

    @Column(nullable = false)
    private String state;

    @Column(name = "area")
    private String area;

    // Location coordinates (for distance calculation)
    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    // Coverage — pincodes where they work: "440001,440022,440023"
    @Column(name = "service_pincodes", columnDefinition = "TEXT")
    private String servicePincodes;

    // Covered districts: "Nagpur,Wardha"
    @Column(name = "service_districts", columnDefinition = "TEXT")
    private String serviceDistricts;

    // Experience in years
    @Column(name = "experience_years")
    private Integer experienceYears;

    // GST Number
    @Column(name = "gst_number", length = 20)
    private String gstNumber;

    // Work category: "Civil,Structural,Interior"
    @Column(name = "work_categories", columnDefinition = "TEXT")
    private String workCategories;

    // Working pattern: "With Material,Labour Rate"
    @Column(name = "working_pattern", columnDefinition = "TEXT")
    private String workingPattern;

    // Grade (0-5 stars, updated by admin)
    @Column(nullable = false)
    private Integer grade = 0;

    // Subscription
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PackagePlan packagePlan ;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_package_id")
    private SubscriptionPackage currentPackage;

    @Column(name = "package_amount")
    private Integer packageAmount = 0; // ₹ paid

    @Column(name = "package_discount")
    private Double packageDiscount;

    @Column(name = "package_gst")
    private Double packageGst;
    
    @Column(name = "subscription_start")
    private LocalDate subscriptionStart;

    @Column(name = "subscription_expiry")
    private LocalDate subscriptionExpiry;

    // Metrics
    @Column(name = "total_leads_sent")
    private Integer totalLeadsSent = 0;

    @Column(name = "total_finals")
    private Integer totalFinals = 0; // leads marked Site Final

    @Column(name = "hot_leads_sent")
    private Integer hotLeadsSent = 0;

    @Column(name = "warm_leads_sent")
    private Integer warmLeadsSent = 0;

    @Column(name = "cold_leads_sent")
    private Integer coldLeadsSent = 0;

    @Column(name = "total_leads_accepted")
    private Integer totalLeadsAccepted = 0;
    // Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractorStatus status = ContractorStatus.ACTIVE;

    @Column(name = "block_reason")
    private String blockReason;

    // Who registered this contractor
    @Column(name = "registered_by")
    private String registeredBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registered_by_employee_id")
    private Employee registeredByEmployee;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── Self-registration fields ───────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "registration_status", nullable = false)
    private RegistrationStatus registrationStatus = RegistrationStatus.PENDING;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    // true = self-registered via website, false = admin-registered
    @Column(name = "self_registered")
    private Boolean selfRegistered = true;

    // OTP-verified mobile (set during self-registration)
    @Column(name = "mobile_verified")
    private Boolean mobileVerified = false;

    @Column(name = "reviewed_by")
    private String reviewedBy; // admin username who approved/rejected

    @Column(name = "reviewed_at")
    private java.time.LocalDateTime reviewedAt;

    @Column(name = "aadhar_image", length = 500)
    private String aadharImage;
    
    @Column(name = "aadhar_back_image", length = 500)
    private String aadharBackImage;

    @Column(name = "electric_bill_image")
    private String electricBillImage;

    @Column(name = "profile_image")
    private String profileImage;

    // ── helpers ────────────────────────────────────────────────────────────
    @Transient
    public boolean isSubscriptionActive() {
        if (packagePlan == PackagePlan.FREE_5YEAR)
            return true;
        if (subscriptionExpiry == null)
            return false;
        return !LocalDate.now().isAfter(subscriptionExpiry);
    }

    @Transient
    public boolean isAvailable() {
        return status == ContractorStatus.ACTIVE && isSubscriptionActive();
    }

    // null-safe getters for metrics
    public Integer getTotalLeadsSent() { return totalLeadsSent != null ? totalLeadsSent : 0; }
    public Integer getTotalFinals() { return totalFinals != null ? totalFinals : 0; }
    public Integer getHotLeadsSent() { return hotLeadsSent != null ? hotLeadsSent : 0; }
    public Integer getWarmLeadsSent() { return warmLeadsSent != null ? warmLeadsSent : 0; }
    public Integer getColdLeadsSent() { return coldLeadsSent != null ? coldLeadsSent : 0; }
    public Integer getTotalLeadsAccepted() { return totalLeadsAccepted != null ? totalLeadsAccepted : 0; }
}