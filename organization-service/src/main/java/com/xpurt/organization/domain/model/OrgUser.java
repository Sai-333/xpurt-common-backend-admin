package com.xpurt.organization.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Value
@Builder
public class OrgUser {
    UUID id;
    UUID orgId;
    UUID accountId;
    OrgRole role;
    Map<String, Object> permissions;
    UUID invitedBy;
    String inviteToken;
    Instant inviteTokenExpiresAt;
    boolean seatConsumed;
    Instant invitedAt;
    Instant joinedAt;
    Instant createdAt;
    Instant updatedAt;

    public enum OrgRole {
        OWNER, ADMIN, HR_MANAGER, RECRUITER, INTERVIEWER, VIEWER
    }
}

