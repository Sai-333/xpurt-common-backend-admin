package com.xpurt.billing.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Value
@Builder
public class SubscriptionPlan {
    UUID id;
    String name;
    String description;
    PlanType planType;
    Double pricePerSeatMonthly;
    String currency;
    Integer seatMin;
    Integer seatMax;
    Map<String, Object> features;
    Boolean active;
    Instant createdAt;
    Instant updatedAt;

    public enum PlanType {
        BASIC, PROFESSIONAL, ENTERPRISE, CUSTOM
    }
}

