package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.*;

@Data
public class SendOtpRequest {

    @NotBlank(message = "Mobile is required")
    @Pattern(regexp = "^(\\+?91[\\s-]?)?[0-9]{10}$", message = "Mobile must be a valid 10-digit number")
    private String mobile;

    @Pattern(regexp = "^(\\+?91[\\s-]?)?[0-9]{10}$", message = "WhatsApp mobile must be a valid 10-digit number")
    private String altMobile;
}
