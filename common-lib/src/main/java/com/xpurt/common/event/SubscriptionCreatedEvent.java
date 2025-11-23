package com.xpurt.common.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class SubscriptionCreatedEvent implements DomainEvent {
    private final UUID eventId;
    private final Instant occurredAt;
    private final UUID subscriptionId;
    private final UUID orgId;
    private final UUID planId;
    private final Integer seatsPurchased;
    private final BigDecimal monthlyAmount;

    @Override
    public String getEventType() {
        return "SubscriptionCreated";
    }
}

