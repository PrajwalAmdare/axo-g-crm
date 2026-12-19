package com.axog.crm.dto.response;

import com.axog.crm.enums.LeadStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeadStatusHistoryResponse {
    private Long id;
    private Long leadId;
    private LeadStatus fromStatus;
    private LeadStatus toStatus;
    private String note;
    private String changedBy;
    private LocalDateTime changedAt;
    private Boolean reminderCleared;
}
