package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.*;

@Data
public class SendOtpRequest {

    @NotBlank(message = "Mobile is required")
    @Size(min = 10, max = 10, message = "Mobile must be 10 digits")
    @Pattern(regexp = "\\d{10}", message = "Mobile must be numeric")
    private String mobile;
}
