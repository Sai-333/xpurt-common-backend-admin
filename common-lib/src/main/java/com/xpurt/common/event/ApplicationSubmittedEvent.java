package com.xpurt.common.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class ApplicationSubmittedEvent implements DomainEvent {
    private final UUID eventId;
    private final Instant occurredAt;
    private final UUID applicationId;
    private final UUID jobId;
    private final UUID candidateId;
    private final UUID orgId;

    @Override
    public String getEventType() {
        return "ApplicationSubmitted";
    }
}

