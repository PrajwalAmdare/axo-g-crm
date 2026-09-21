package com.axog.crm.dto.response;

import lombok.Data;

@Data
public class DashboardStatsResponse {
    private long totalLeads;
    private long urgentLeads;
    private long unassignedLeads;
    private long assignedLeads;
    private long activeContractors;
    private long totalEmployees;
    private long todayLeads;
}
