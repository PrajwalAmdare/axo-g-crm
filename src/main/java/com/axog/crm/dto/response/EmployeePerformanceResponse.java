package com.axog.crm.dto.response;

import lombok.Data;

@Data
public class EmployeePerformanceResponse {
    private Long id;
    private String name;
    private String username;
    private String role;
    private long leadsCreated;
    private long statusUpdates;
    private long leadsAssigned;
    private long remindersCleared;
    private long notInterestedCount;
    private long notInterestedOnlyCount;
    private long workStartedCount;
    private long siteWorkStartCount;
    private long siteFinalCount;
    private long totalActions;
}
