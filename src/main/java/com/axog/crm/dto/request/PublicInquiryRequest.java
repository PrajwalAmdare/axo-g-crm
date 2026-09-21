package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.*;

@Data
public class PublicInquiryRequest {

    @NotBlank(message = "Name is required")
    private String customerName;

    @NotBlank(message = "Mobile is required")
    @Size(min = 10, max = 10)
    @Pattern(regexp = "\\d{10}")
    private String mobile;

    @NotBlank(message = "OTP is required")
    @Size(min = 6, max = 6)
    private String otp;

    @NotBlank(message = "Pincode is required")
    @Size(min = 6, max = 6)
    private String pincode;

    private String district;
    private String state;
    private String city;
    private String workArea;
    private String constructionWork;
    private String budget;
    private String message;
    private String sourcePage;
    private String sourceUrl;
}
