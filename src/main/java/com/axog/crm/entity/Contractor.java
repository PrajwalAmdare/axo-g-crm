package com.axog.crm.entity;

import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.RegistrationStatus;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.Formula;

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

    // Grade (0-5 stars, updated by admin) + optional string grade label ("A", "B", "C+", "C++", "C+++", "D")
    @Column(nullable = false)
    private Integer grade = 0;

    @Column(name = "grade_label", length = 20)
    private String gradeLabel;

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

    // Metrics (live active assignments matching contractor app: SEND / SENT / ACCEPTED)
    @Formula("(SELECT COUNT(*) FROM lead_assignments a WHERE a.contractor_id = id AND a.status IN ('SEND', 'SENT', 'ACCEPTED'))")
    private Integer totalLeadsSent = 0;

    @Formula("(SELECT COUNT(*) FROM lead_assignments a WHERE a.contractor_id = id AND a.status IN ('SEND', 'SENT', 'ACCEPTED') AND a.contractor_action = 'SITE_FINAL')")
    private Integer totalFinals = 0; // leads marked Site Final

    @Formula("(SELECT COUNT(*) FROM lead_assignments a JOIN leads l ON a.lead_id = l.id WHERE a.contractor_id = id AND a.status IN ('SEND', 'SENT', 'ACCEPTED') AND l.status = 'HOT')")
    private Integer hotLeadsSent = 0;

    @Formula("(SELECT COUNT(*) FROM lead_assignments a JOIN leads l ON a.lead_id = l.id WHERE a.contractor_id = id AND a.status IN ('SEND', 'SENT', 'ACCEPTED') AND l.status = 'WARM')")
    private Integer warmLeadsSent = 0;

    @Formula("(SELECT COUNT(*) FROM lead_assignments a JOIN leads l ON a.lead_id = l.id WHERE a.contractor_id = id AND a.status IN ('SEND', 'SENT', 'ACCEPTED') AND l.status = 'COLD')")
    private Integer coldLeadsSent = 0;

    @Formula("(SELECT COUNT(*) FROM lead_assignments a JOIN leads l ON a.lead_id = l.id WHERE a.contractor_id = id AND a.status IN ('SEND', 'SENT', 'ACCEPTED') AND l.status = 'INTERESTED')")
    private Integer interestedLeadsSent = 0;

    @Formula("(SELECT COUNT(*) FROM lead_assignments a WHERE a.contractor_id = id AND a.status = 'ACCEPTED')")
    private Integer totalLeadsAccepted = 0;

    @Formula("(SELECT COUNT(*) FROM lead_assignments a WHERE a.contractor_id = id AND a.status IN ('SEND', 'SENT', 'ACCEPTED') AND a.is_interested = true)")
    private Integer totalInterestedLeads = 0;
    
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

    @Column(name = "is_lazy", nullable = false)
    private Boolean isLazy = false;

    @Column(name = "warning_level", nullable = false)
    private Integer warningLevel = 0;

    @Column(name = "leads_on_hold", nullable = false, columnDefinition = "boolean default false")
    private Boolean leadsOnHold = false;

    // ── helpers ────────────────────────────────────────────────────────────
    public Boolean getLeadsOnHold() {
        return leadsOnHold != null ? leadsOnHold : false;
    }

    public void setLeadsOnHold(Boolean leadsOnHold) {
        this.leadsOnHold = leadsOnHold != null ? leadsOnHold : false;
    }

    public Boolean getIsLazy() {
        return isLazy != null ? isLazy : false;
    }

    public void setIsLazy(Boolean isLazy) {
        this.isLazy = isLazy != null ? isLazy : false;
    }

    public Integer getWarningLevel() {
        return warningLevel != null ? warningLevel : 0;
    }

    public void setWarningLevel(Integer warningLevel) {
        this.warningLevel = warningLevel != null ? warningLevel : 0;
    }

    @Transient
    public String getEffectiveGradeString() {
        if (gradeLabel != null && !gradeLabel.trim().isEmpty()) {
            return gradeLabel.trim();
        }
        return String.valueOf(grade != null ? grade : 0);
    }

    @Transient
    public boolean hasValidSubscription() {
        if (packagePlan == PackagePlan.FREE_5YEAR)
            return true;
        if (subscriptionExpiry == null)
            return false;
        return !LocalDate.now().isAfter(subscriptionExpiry);
    }

    @Transient
    public boolean isExpired() {
        if (packagePlan == PackagePlan.FREE_5YEAR)
            return false;
        if (status == ContractorStatus.SUBSCRIPTION_EXPIRED)
            return true;
        return subscriptionExpiry != null && LocalDate.now().isAfter(subscriptionExpiry);
    }

    @Transient
    public boolean isSubscriptionActive() {
        if (Boolean.TRUE.equals(getLeadsOnHold()))
            return false;
        return hasValidSubscription();
    }

    @Transient
    public boolean isPaid() {
        return isSubscriptionActive();
    }

    @Transient
    public boolean isUnpaid() {
        return (status == ContractorStatus.ACTIVE
                || status == ContractorStatus.LAZY_PROFILE
                || status == ContractorStatus.PENDING_APPROVAL)
                && !hasValidSubscription()
                && !isExpired();
    }

    @Transient
    public ContractorStatus getEffectiveStatus() {
        if (status == ContractorStatus.ACTIVE && isExpired()) {
            return ContractorStatus.SUBSCRIPTION_EXPIRED;
        }
        return status;
    }

    @Transient
    public String getInactiveStatusReason() {
        ContractorStatus eff = getEffectiveStatus();
        if (eff == null) {
            return null;
        }
        switch (eff) {
            case SUBSCRIPTION_EXPIRED:
                return "Pack Expired";
            case BLOCKED:
                return "Banned";
            case DEACTIVATED:
                return "Deactive";
            case NOT_REGISTERED:
                return "Not Registered";
            case PENDING_APPROVAL:
                return "Pending Approval";
            case ACTIVE:
            case LAZY_PROFILE:
                if (Boolean.TRUE.equals(getLeadsOnHold())) {
                    return "Leads On Hold";
                }
                if (!hasValidSubscription()) {
                    return "Unpaid";
                }
                return null;
            default:
                return null;
        }
    }

    @Transient
    public boolean isNewContractor() {
        if (createdAt == null) {
            return false;
        }
        if (getInactiveStatusReason() != null) {
            return false;
        }
        LocalDate registeredDate = createdAt.toLocalDate();
        return !LocalDate.now().isAfter(registeredDate.plusMonths(1));
    }

    @Transient
    public boolean isAvailable() {
        if (status == ContractorStatus.BLOCKED
                || status == ContractorStatus.DEACTIVATED
                || status == ContractorStatus.SUBSCRIPTION_EXPIRED
                || status == ContractorStatus.PENDING_APPROVAL
                || status == ContractorStatus.NOT_REGISTERED) {
            return false;
        }
        // Active contractors with valid subscriptions receive new leads (including lazy profiles)
        return (status == ContractorStatus.ACTIVE || status == ContractorStatus.LAZY_PROFILE || Boolean.TRUE.equals(isLazy)) && isSubscriptionActive();
    }

    // null-safe getters for metrics
    public Integer getTotalLeadsSent() { return totalLeadsSent != null ? totalLeadsSent : 0; }
    public Integer getTotalFinals() { return totalFinals != null ? totalFinals : 0; }
    public Integer getHotLeadsSent() { return hotLeadsSent != null ? hotLeadsSent : 0; }
    public Integer getWarmLeadsSent() { return warmLeadsSent != null ? warmLeadsSent : 0; }
    public Integer getInterestedLeadsSent() { return interestedLeadsSent != null ? interestedLeadsSent : 0; }
    public Integer getColdLeadsSent() { return coldLeadsSent != null ? coldLeadsSent : 0; }
    public Integer getTotalLeadsAccepted() { return totalLeadsAccepted != null ? totalLeadsAccepted : 0; }
    public Integer getTotalInterestedLeads() { return totalInterestedLeads != null ? totalInterestedLeads : 0; }
}
