package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class BlockRequest {
    @NotBlank(message = "Reason is required")
    private String reason;
}
