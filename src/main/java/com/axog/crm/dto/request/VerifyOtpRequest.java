package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.*;

@Data
public class VerifyOtpRequest {

    @NotBlank
    @Size(min = 10, max = 10)
    private String mobile;

    @NotBlank(message = "OTP is required")
    @Size(min = 6, max = 6, message = "OTP must be 6 digits")
    private String otp;
}
