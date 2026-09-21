package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.*;

@Data
public class GradeUpdateRequest {

    @NotNull(message = "Grade is required")
    @Min(value = 0, message = "Grade min is 0")
    @Max(value = 5, message = "Grade max is 5")
    private Integer grade;

    private String reason; // logged to audit
}
