package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class ContractorActionRequest {

    // CALLED | MEETING_FIXED | VISIT_FIXED | SITE_FINAL
    // | NOT_INTERESTED | TOO_FAR
    @NotBlank(message = "Action is required")
    private String action;

    private String note;
}