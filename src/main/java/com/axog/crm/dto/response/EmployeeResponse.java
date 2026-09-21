package com.axog.crm.dto.response;

import com.axog.crm.entity.Employee;
import com.axog.crm.enums.Role;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class EmployeeResponse {

    private Long id;
    private String name;
    private String username;
    private String mobile;
    private String email;
    private Role role;
    private String assignedDistricts;
    private String assignedStates;
    private List<String> districtList;
    private List<String> stateList;
    private Boolean isActive;
    private String createdBy;
    private LocalDateTime createdAt;

    public static EmployeeResponse from(Employee e) {
        EmployeeResponse r = new EmployeeResponse();
        r.id = e.getId();
        r.name = e.getName();
        r.username = e.getUsername();
        r.mobile = e.getMobile();
        r.email = e.getEmail();
        r.role = e.getRole();
        r.assignedDistricts = e.getAssignedDistricts();
        r.assignedStates = e.getAssignedStates();
        r.districtList = e.getDistrictList();
        r.stateList = e.getStateList();
        r.isActive = e.getIsActive();
        r.createdBy = e.getCreatedBy();
        r.createdAt = e.getCreatedAt();
        return r;
    }
}
