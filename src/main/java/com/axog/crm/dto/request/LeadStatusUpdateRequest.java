package com.axog.crm.dto.request;

import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.LeadStatus;
import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class LeadStatusUpdateRequest {
    @NotNull
    private LeadStatus status;
    private String note;
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "dd/MM/yyyy")
    private java.time.LocalDate followUpDate;
    private boolean clearFollowUpDate;
    private AssignmentStatus assignmentStatus;
    private String workArea;
    private String workDate;
    private boolean clearWorkDate;
}
