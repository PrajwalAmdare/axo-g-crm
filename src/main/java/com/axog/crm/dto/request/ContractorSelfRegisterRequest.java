package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.*;

@Data
public class ContractorSelfRegisterRequest {

    // ── Step 1: OTP-verified mobile ──────────────────────────────────────
    @NotBlank(message = "Mobile is required")
    @Size(min = 10, max = 10, message = "Mobile must be 10 digits")
    @Pattern(regexp = "\\d{10}", message = "Mobile must be numeric")
    private String mobile;

    @NotBlank(message = "OTP is required")
    @Size(min = 6, max = 6, message = "OTP must be 6 digits")
    private String otp;

    // ── Step 2: Profile ───────────────────────────────────────────────────
    @NotBlank(message = "Name is required")
    private String contractorName;

    private String firmName;
    private String altMobile;
    private String email;

    // ── Step 3: Location ──────────────────────────────────────────────────
    @NotBlank(message = "Pincode is required")
    @Size(min = 6, max = 6)
    private String pincode;

    @NotBlank(message = "District is required")
    private String district;

    @NotBlank(message = "State is required")
    private String state;

    private String area;

    private String homeAddress;
    private String officeAddress;
    private String landmark;

    // service coverage
    private String servicePincodes;
    private String serviceDistricts;

    // ── Step 4: Professional ──────────────────────────────────────────────
    private Integer experienceYears;
    private String  gstNumber;

    @NotBlank(message = "Work categories required")
    private String workCategories;   // "Civil,Structural"
    
    private String workingPattern;

    // ── Coordinates ───────────────────────────────────────────────────────
    private java.math.BigDecimal latitude;
    private java.math.BigDecimal longitude;
}
