package com.axog.crm.dto.response;

import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ContractorResponse {

    private Long id;
    private String contractorName;
    private String name;
    private String displayName;
    private Boolean isLazy;
    private Boolean lazyProfile;
    private Boolean isNewContractor;
    private Integer warningLevel;
    private String warningStatus;
    private String inactiveStatusReason;
    private String firmName;
    private String mobile;
    private String altMobile;
    private String email;
    private String homeAddress;
    private String officeAddress;
    private String landmark;
    private String pincode;
    private String district;
    private String state;
    private String area;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String servicePincodes;
    private String serviceDistricts;
    private Integer experienceYears;
    private String gstNumber;
    private String workCategories;
    private String workingPattern;
    private Integer grade;
    private String gradeLabel;
    private String displayGrade;
    private PackagePlan packagePlan;
    private Long packageId;
    private String packageName;
    private String packageColor;
    private Integer packageAmount;
    private Double packageDiscount;
    private Double packageGst;
    private LocalDate subscriptionStart;
    private LocalDate subscriptionExpiry;
    private boolean subscriptionActive;
    @com.fasterxml.jackson.annotation.JsonProperty("isPaid")
    private boolean isPaid;
    private Boolean leadsOnHold;
    private Integer totalLeadsSent;
    private Integer hotLeadsSent;
    private Integer warmLeadsSent;
    private Integer interestedLeadsSent;
    private Integer coldLeadsSent;
    private Integer totalLeadsAccepted;
    private Integer totalFinals;
    private Integer totalInterestedLeads;
    private ContractorStatus status;
    private String blockReason;
    private String registeredBy;
    private LocalDateTime createdAt;
    private String aadharImage;
    private String aadharBackImage;
    private String electricBillImage;
    private String profileImage;
    private String rejectionReason;
    
    // Performance metrics
    private Long assignedCount;
    private Long acceptedCount;
    private Long hotLeadsCount;
    private Long warmLeadsCount;
    private Long coldLeadsCount;

    // For smart matching response only
    private Double distanceKm;

    public static ContractorResponse from(Contractor c) {
        ContractorResponse r = new ContractorResponse();
        r.id = c.getId();
        r.contractorName = c.getContractorName();
        r.name = c.getContractorName();
        r.isLazy = Boolean.TRUE.equals(c.getIsLazy());
        r.lazyProfile = Boolean.TRUE.equals(c.getIsLazy()) || c.getStatus() == ContractorStatus.LAZY_PROFILE;
        r.isNewContractor = c.isNewContractor();
        r.warningLevel = c.getWarningLevel();
        r.warningStatus = (c.getWarningLevel() != null && c.getWarningLevel() > 0) ? ("Warning " + c.getWarningLevel()) : null;
        r.inactiveStatusReason = c.getInactiveStatusReason();
        r.displayName = Boolean.TRUE.equals(c.getIsLazy())
                ? (c.getContractorName() != null ? c.getContractorName() : "") + " (Lazy Profile)"
                : c.getContractorName();
        r.firmName = c.getFirmName();
        r.mobile = c.getMobile();
        r.altMobile = c.getAltMobile();
        r.email = c.getEmail();
        String cleanDist = com.axog.crm.util.AddressSanitizer.cleanDistrictName(c.getDistrict());
        r.district = cleanDist;
        r.homeAddress = com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(c.getHomeAddress(), cleanDist);
        r.officeAddress = com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(c.getOfficeAddress(), cleanDist);
        r.landmark = c.getLandmark();
        r.pincode = c.getPincode();
        r.state = c.getState();
        r.area = com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(c.getArea(), cleanDist);
        r.latitude = c.getLatitude();
        r.longitude = c.getLongitude();
        r.servicePincodes = c.getServicePincodes();
        r.serviceDistricts = com.axog.crm.util.AddressSanitizer.normalizeDistrictsList(c.getServiceDistricts());
        r.experienceYears = c.getExperienceYears();
        r.gstNumber = c.getGstNumber();
        r.workCategories = c.getWorkCategories();
        r.workingPattern = c.getWorkingPattern();
        r.grade = c.getGrade();
        r.gradeLabel = c.getGradeLabel();
        r.displayGrade = c.getEffectiveGradeString();
        r.packagePlan = c.getPackagePlan();
        if (c.getCurrentPackage() != null) {
            r.packageId = c.getCurrentPackage().getId();
            r.packageName = c.getCurrentPackage().getPackageName();
            r.packageColor = c.getCurrentPackage().getColor();
        }
        if (r.packageColor == null || r.packageColor.trim().isEmpty()) {
            if (c.getPackagePlan() != null) {
                r.packageColor = c.getPackagePlan().getDefaultColor();
            } else {
                r.packageColor = "#ffffff";
            }
        }
        r.packageAmount = c.getPackageAmount();
        r.packageDiscount = c.getPackageDiscount();
        r.packageGst = c.getPackageGst();
        r.subscriptionStart = c.getSubscriptionStart();
        r.subscriptionExpiry = c.getSubscriptionExpiry();
        r.subscriptionActive = c.isSubscriptionActive();
        r.isPaid = c.isPaid();
        r.leadsOnHold = Boolean.TRUE.equals(c.getLeadsOnHold());
        r.totalLeadsSent = c.getTotalLeadsSent();
        r.hotLeadsSent = c.getHotLeadsSent();
        r.warmLeadsSent = c.getWarmLeadsSent();
        r.interestedLeadsSent = c.getInterestedLeadsSent();
        r.coldLeadsSent = c.getColdLeadsSent();
        r.totalLeadsAccepted = c.getTotalLeadsAccepted();
        r.totalFinals = c.getTotalFinals();
        r.totalInterestedLeads = c.getTotalInterestedLeads();
        
        // Also map to the Count suffix fields for compatibility
        r.assignedCount = c.getTotalLeadsSent() != null ? c.getTotalLeadsSent().longValue() : 0L;
        r.acceptedCount = c.getTotalLeadsAccepted() != null ? c.getTotalLeadsAccepted().longValue() : 0L;
        r.hotLeadsCount = c.getHotLeadsSent() != null ? c.getHotLeadsSent().longValue() : 0L;
        r.warmLeadsCount = c.getWarmLeadsSent() != null ? c.getWarmLeadsSent().longValue() : 0L;
        r.coldLeadsCount = c.getColdLeadsSent() != null ? c.getColdLeadsSent().longValue() : 0L;
        if (c.getStatus() == ContractorStatus.ACTIVE && c.isExpired()) {
            r.status = ContractorStatus.SUBSCRIPTION_EXPIRED;
        } else {
            r.status = c.getStatus();
        }
        r.blockReason = c.getBlockReason();
        r.registeredBy = c.getRegisteredBy();
        r.createdAt = c.getCreatedAt();
        r.aadharImage = c.getAadharImage();
        r.aadharBackImage = c.getAadharBackImage();
        r.electricBillImage = c.getElectricBillImage();
        r.profileImage = c.getProfileImage();
        r.rejectionReason = c.getRejectionReason();
        return r;
    }
}
