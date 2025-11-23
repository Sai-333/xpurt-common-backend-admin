package com.xpurt.billing.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseSubscriptionRequest {
    @NotNull
    private UUID planId;

    @NotNull
    private Integer seatsPurchased;

    private String billingCycle; // MONTHLY, QUARTERLY, YEARLY
}

