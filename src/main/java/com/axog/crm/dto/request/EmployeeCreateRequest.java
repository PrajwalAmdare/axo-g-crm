package com.axog.crm.dto.request;

import com.axog.crm.enums.Role;
import lombok.Data;

import javax.validation.constraints.*;

@Data
public class EmployeeCreateRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 30, message = "Username must be 4-30 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username: only letters, numbers, underscore")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Mobile is required")
    @Size(min = 10, max = 10, message = "Mobile must be 10 digits")
    @Pattern(regexp = "\\d{10}", message = "Mobile must be numeric")
    private String mobile;

    private String email;

    private Role role = Role.EMPLOYEE;

    // comma-separated: "Nagpur,Wardha" or "ALL"
    private String assignedDistricts;
    private String assignedStates;
}