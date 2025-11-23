package com.xpurt.billing.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class OrganizationSubscription {
    UUID id;
    UUID orgId;
    UUID planId;
    Integer seatsPurchased;
    Integer seatsUsed;
    BillingCycle billingCycle;
    SubscriptionStatus status;
    Instant currentPeriodStart;
    Instant currentPeriodEnd;
    Instant trialEnd;
    Instant cancelledAt;
    Instant createdAt;
    Instant updatedAt;

    public enum BillingCycle {
        MONTHLY, QUARTERLY, YEARLY
    }

    public enum SubscriptionStatus {
        ACTIVE, SUSPENDED, CANCELLED, TRIAL
    }
}

