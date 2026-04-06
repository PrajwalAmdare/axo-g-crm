package com.axog.crm.dto.request;

import com.axog.crm.enums.PackagePlan;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class SubscriptionRequest {

    @NotNull
    private PackagePlan plan;

    @NotNull
    private Integer amount;

    @NotNull
    private String startDate; // YYYY-MM-DD

    @NotNull
    private String expiryDate; // YYYY-MM-DD

    private String paymentReference;
}