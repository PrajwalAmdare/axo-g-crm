package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.NotNull;
import com.axog.crm.enums.ContractorAction;

@Data
public class ContractorActionRequest {

    // CALLED | MEETING_FIXED | VISIT_FIXED | SITE_FINAL
    // | NOT_INTERESTED | TOO_FAR
    @NotNull(message = "Action is required")
    private ContractorAction action;

    private String note;
}