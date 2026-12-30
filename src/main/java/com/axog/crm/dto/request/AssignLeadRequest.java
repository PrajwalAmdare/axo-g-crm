package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.*;
import java.util.List;

@Data
public class AssignLeadRequest {

    @NotNull(message = "At least one contractor required")
    @Size(min = 1, max = 10, message = "Can assign to max 10 contractors")
    private List<Long> contractorIds;

    private String note;

    private Boolean allowOutOfRadius;
}
