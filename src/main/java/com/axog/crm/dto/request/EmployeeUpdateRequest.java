package com.axog.crm.dto.request;

import com.axog.crm.enums.Role;
import lombok.Data;

@Data
public class EmployeeUpdateRequest {
    private String name;
    private String mobile;
    private String email;
    private Role role;
    private String assignedDistricts;
    private String assignedStates;
    private String newPassword; // optional
}
