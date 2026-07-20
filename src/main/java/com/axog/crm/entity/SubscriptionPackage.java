package com.axog.crm.entity;

import com.axog.crm.enums.PackagePlan;
import lombok.Data;
import javax.persistence.*;

@Data
@Entity
@Table(name = "subscription_packages")
public class SubscriptionPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String packageName;

    @Column(nullable = false)
    private Integer price;

    @Column(name = "duration_days", nullable = false)
    private Integer durationDays;

    @Column(nullable = false)
    private String district; // "ALL" or specific district name

    @Column(nullable = false)
    private String state; // "ALL" or specific state name

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_type", nullable = false)
    private PackagePlan planType;

    @Column(nullable = true)
    private Double discount; // Discount percentage or amount

    @Column(nullable = true)
    private Double gst; // GST percentage

    @Column(nullable = true)
    private String color;

    @Column(name = "is_active")
    private Boolean isActive = true;
}
