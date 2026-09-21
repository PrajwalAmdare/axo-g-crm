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
import java.util.stream.Collectors;

@Data
@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true, length = 10)
    private String mobile;

    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.ADMIN;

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
        if (assignedDistricts == null || assignedDistricts.trim().isEmpty()) {
            return Collections.emptyList();
        }
        if ("ALL".equalsIgnoreCase(assignedDistricts.trim())) {
            return Collections.singletonList("ALL");
        }
        return Arrays.stream(assignedDistricts.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
    }

    @Transient
    public List<String> getStateList() {
        if (assignedStates == null || assignedStates.trim().isEmpty()) {
            return Collections.emptyList();
        }
        if ("ALL".equalsIgnoreCase(assignedStates.trim())) {
            return Collections.singletonList("ALL");
        }
        return Arrays.stream(assignedStates.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
    }

    @Transient
    public boolean isSuperAdmin() {
        return role == Role.SUPER_ADMIN;
    }
}
