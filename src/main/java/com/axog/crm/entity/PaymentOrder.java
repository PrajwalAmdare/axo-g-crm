package com.axog.crm.entity;

import com.axog.crm.enums.PackagePlan;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "payment_orders")
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contractor_id", nullable = false)
    private Contractor contractor;

    // Razorpay order ID
    @Column(name = "razorpay_order_id", unique = true, length = 100)
    private String razorpayOrderId;

    // Razorpay payment ID (filled after success)
    @Column(name = "razorpay_payment_id")
    private String razorpayPaymentId;

    // Razorpay signature (filled after success)
    @Column(name = "razorpay_signature")
    private String razorpaySignature;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan")
    private PackagePlan plan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_package_id")
    private SubscriptionPackage subscriptionPackage;

    // Amount in paise (₹2000 = 200000)
    @Column(nullable = false)
    private Integer amount;

    @Column(nullable = false)
    private String currency = "INR";

    // CREATED | SUCCESS | FAILED | REFUNDED
    @Column(nullable = false)
    private String status = "CREATED";

    @Column(name = "failure_reason")
    private String failureReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;
}
