package com.axog.crm.dto.response;

import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ContractorAuthResponse {
    private String          token;
    private String          refreshToken;
    private Long            contractorId;
    private String          name;
    private String          firmName;
    private ContractorStatus status;
    private PackagePlan     packagePlan;
    private LocalDate       subscriptionExpiry;
    private boolean         subscriptionActive;
    @com.fasterxml.jackson.annotation.JsonProperty("isPaid")
    private boolean         isPaid;
    private String          grade;
    private Integer         gradeStars;
    private String          displayName;
    private Boolean         isLazy;
    private Boolean         lazyProfile;
    private Integer         warningLevel;
    private String          warningStatus;
}
