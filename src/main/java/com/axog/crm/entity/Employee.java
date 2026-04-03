package com.axog.crm.entity;

import com.axog.crm.enums.Role;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Data
@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true, length = 10)
    private String mobile;

    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.EMPLOYEE;

    // Comma-separated district names: "Nagpur,Wardha,Amravati"
    // or "ALL" for SUPER_ADMIN
    @Column(name = "assigned_districts", columnDefinition = "TEXT")
    private String assignedDistricts;

    // Comma-separated state names: "Maharashtra,Madhya Pradesh"
    // or "ALL" for SUPER_ADMIN
    @Column(name = "assigned_states", columnDefinition = "TEXT")
    private String assignedStates;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_by")
    private String createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── helpers ────────────────────────────────────────────────────────────
    @Transient
    public List<String> getDistrictList() {
        if (assignedDistricts == null || assignedDistricts.trim().isEmpty()
                || "ALL".equalsIgnoreCase(assignedDistricts)) {
            return Collections.emptyList();
        }
        return Arrays.asList(assignedDistricts.split(","));
    }

    @Transient
    public List<String> getStateList() {
        if (assignedStates == null || assignedStates.trim().isEmpty()
                || "ALL".equalsIgnoreCase(assignedStates)) {
            return Collections.emptyList();
        }
        return Arrays.asList(assignedStates.split(","));
    }

    @Transient
    public boolean isSuperAdmin() {
        return role == Role.SUPER_ADMIN;
    }
}