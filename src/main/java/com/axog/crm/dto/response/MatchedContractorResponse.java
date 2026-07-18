package com.axog.crm.dto.response;

import lombok.Data;

@Data
public class MatchedContractorResponse {
    private Long id;
    private String contractorName;
    private String firmName;
    private Integer matchScore;
    private String pincode;
    private String district;
    private Integer grade;
    private String packageName;
    private Integer packageAmount;
    private Double distanceKm;
    private Integer experienceYears;
    private String workCategories;
    private boolean subscriptionActive;
    private Integer totalFinals;
    private Integer totalLeadsSent;
    private String packageColor;
    private java.time.LocalDate subscriptionExpiry;
}