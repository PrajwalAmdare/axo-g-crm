package com.axog.crm.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class ApproveRejectRequest {
    // APPROVED or REJECTED
    @NotBlank
    private String action;

    // Required when action = REJECTED
    private String reason;

    // Optional: set initial package on approval
    private String packagePlan;   // COPPER | SILVER | GOLDEN | PLATINUM | DIAMOND
    private Long packageId;
    private Integer packageAmount;
    private Double packageDiscount;
    private Double packageGst;
    private String subscriptionStart; // YYYY-MM-DD
    private String subscriptionExpiry; // YYYY-MM-DD
}
