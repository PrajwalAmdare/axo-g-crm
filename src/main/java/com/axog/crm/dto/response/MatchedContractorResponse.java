package com.axog.crm.dto.response;

import com.axog.crm.enums.ContractorStatus;
import lombok.Data;

@Data
public class MatchedContractorResponse {
    private Long id;
    private String contractorName;
    private String name;
    private String displayName;
    private Boolean isLazy;
    private Boolean lazyProfile;
    private Integer warningLevel;
    private ContractorStatus contractorStatus;
    private String contractorStatusReason;
    private Boolean contractorAvailable;
    private Boolean alreadyAssigned;
    private Boolean isNewContractor;
    private String firmName;
    private Integer matchScore;
    private String pincode;
    private String district;
    private Boolean otherDistrict;
    private Integer grade;
    private String gradeLabel;
    private String displayGrade;
    private String packageName;
    private Integer packageAmount;
    private Double distanceKm;
    private String roadDuration;
    private Boolean isRoadDistance;
    private Integer experienceYears;
    private String workCategories;
    private boolean subscriptionActive;
    private Boolean outOfRadius;
    private Double serviceRadiusKm;
    private Integer totalFinals;
    private Integer totalLeadsSent;
    private Integer hotLeadsSent;
    private Integer warmLeadsSent;
    private Integer coldLeadsSent;
    private Integer totalLeadsAccepted;
    private String packageColor;
    private java.time.LocalDate subscriptionExpiry;
    private Integer totalInterestedLeads;
}
