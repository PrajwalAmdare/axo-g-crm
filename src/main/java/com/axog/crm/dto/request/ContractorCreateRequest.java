package com.axog.crm.dto.request;

import com.axog.crm.enums.PackagePlan;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Data
public class ContractorCreateRequest {

    @NotBlank(message = "Name is required")
    private String contractorName;

    private String firmName;

    @NotBlank(message = "Mobile is required")
    @Size(min = 10, max = 10, message = "Mobile must be 10 digits")
    @Pattern(regexp = "\\d{10}", message = "Mobile must be numeric")
    private String mobile;

    private String altMobile;
    private String email;
    private String homeAddress;
    private String officeAddress;
    private String landmark;

    @NotBlank(message = "Pincode is required")
    @Size(min = 6, max = 6, message = "Pincode must be 6 digits")
    private String pincode;

    @NotBlank(message = "District is required")
    private String district;

    @NotBlank(message = "State is required")
    private String state;

    private String area;

    private BigDecimal latitude;
    private BigDecimal longitude;

    // "440001,440022,440023"
    private String servicePincodes;

    // "Nagpur,Wardha"
    private String serviceDistricts;

    private Integer experienceYears;
    private String gstNumber;
    private String workCategories; // "Civil,Structural"
    private String workingPattern;

    private Integer grade;
    private String gradeLabel;
    private PackagePlan packagePlan;
    private Integer packageAmount;

    // Subscription dates
    private String subscriptionStart; // YYYY-MM-DD
    private String subscriptionExpiry; // YYYY-MM-DD

    private Boolean isLazy;
    private Integer warningLevel;
    private Boolean leadsOnHold;

    @JsonSetter("grade")
    public void setGrade(Object val) {
        if (val == null) {
            this.grade = null;
            return;
        }
        if (val instanceof Number) {
            this.grade = ((Number) val).intValue();
            return;
        }
        String str = val.toString().trim();
        if (str.isEmpty()) {
            this.grade = null;
            return;
        }
        try {
            this.grade = Integer.parseInt(str);
        } catch (NumberFormatException e) {
            this.gradeLabel = str;
            this.grade = GradeUpdateRequest.mapLabelToStars(str);
        }
    }
}
