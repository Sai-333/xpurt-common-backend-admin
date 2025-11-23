package com.xpurt.common.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class JobPublishedEvent implements DomainEvent {
    private final UUID eventId;
    private final Instant occurredAt;
    private final UUID jobId;
    private final UUID orgId;
    private final String title;
    private final String description;

    @Override
    public String getEventType() {
        return "JobPublished";
    }
}

