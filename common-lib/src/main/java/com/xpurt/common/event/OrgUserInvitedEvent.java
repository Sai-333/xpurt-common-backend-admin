package com.xpurt.common.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class OrgUserInvitedEvent implements DomainEvent {
    private final UUID eventId;
    private final Instant occurredAt;
    private final UUID orgId;
    private final UUID accountId;
    private final String inviteToken;
    private final String email;

    @Override
    public String getEventType() {
        return "OrgUserInvited";
    }
}

