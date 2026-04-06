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
    private String firmName;
    private String mobile;
    private String altMobile;
    private String email;
    private String homeAddress;
    private String officeAddress;
    private String pincode;
    private String district;
    private String state;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String servicePincodes;
    private String serviceDistricts;
    private Integer experienceYears;
    private String gstNumber;
    private String workCategories;
    private Integer grade;
    private PackagePlan packagePlan;
    private Integer packageAmount;
    private LocalDate subscriptionStart;
    private LocalDate subscriptionExpiry;
    private boolean subscriptionActive;
    private Integer totalLeadsSent;
    private Integer totalFinals;
    private ContractorStatus status;
    private String blockReason;
    private String registeredBy;
    private LocalDateTime createdAt;

    // For smart matching response only
    private Double distanceKm;

    public static ContractorResponse from(Contractor c) {
        ContractorResponse r = new ContractorResponse();
        r.id = c.getId();
        r.contractorName = c.getContractorName();
        r.firmName = c.getFirmName();
        r.mobile = c.getMobile();
        r.altMobile = c.getAltMobile();
        r.email = c.getEmail();
        r.homeAddress = c.getHomeAddress();
        r.officeAddress = c.getOfficeAddress();
        r.pincode = c.getPincode();
        r.district = c.getDistrict();
        r.state = c.getState();
        r.latitude = c.getLatitude();
        r.longitude = c.getLongitude();
        r.servicePincodes = c.getServicePincodes();
        r.serviceDistricts = c.getServiceDistricts();
        r.experienceYears = c.getExperienceYears();
        r.gstNumber = c.getGstNumber();
        r.workCategories = c.getWorkCategories();
        r.grade = c.getGrade();
        r.packagePlan = c.getPackagePlan();
        r.packageAmount = c.getPackageAmount();
        r.subscriptionStart = c.getSubscriptionStart();
        r.subscriptionExpiry = c.getSubscriptionExpiry();
        r.subscriptionActive = c.isSubscriptionActive();
        r.totalLeadsSent = c.getTotalLeadsSent();
        r.totalFinals = c.getTotalFinals();
        r.status = c.getStatus();
        r.blockReason = c.getBlockReason();
        r.registeredBy = c.getRegisteredBy();
        r.createdAt = c.getCreatedAt();
        return r;
    }
}