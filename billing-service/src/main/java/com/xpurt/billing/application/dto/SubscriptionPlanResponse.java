package com.xpurt.billing.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlanResponse {
    private UUID id;
    private String name;
    private String description;
    private String planType;
    private Double pricePerSeatMonthly;
    private String currency;
    private Integer seatMin;
    private Integer seatMax;
    private Map<String, Object> features;
    private Boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}

