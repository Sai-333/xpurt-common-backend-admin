package com.xpurt.billing.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {
    private UUID id;
    private UUID orgId;
    private UUID planId;
    private Integer seatsPurchased;
    private Integer seatsUsed;
    private String billingCycle;
    private String status;
    private Instant currentPeriodStart;
    private Instant currentPeriodEnd;
    private Instant trialEnd;
    private Instant cancelledAt;
    private Instant createdAt;
    private Instant updatedAt;
}

