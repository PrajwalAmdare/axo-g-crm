package com.axog.crm.dto.request;

import com.axog.crm.enums.LeadStatus;
import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class LeadStatusUpdateRequest {
    @NotNull
    private LeadStatus status;
    private String note;
    private String followUpDate;
}