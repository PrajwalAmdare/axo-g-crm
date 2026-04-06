package com.axog.crm.dto.response;

import lombok.Data;

@Data
public class MatchedContractorResponse {
    private Long id;
    private String name;
    private String firmName;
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
}