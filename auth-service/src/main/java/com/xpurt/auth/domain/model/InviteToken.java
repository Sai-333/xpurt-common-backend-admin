package com.xpurt.auth.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class InviteToken {
    String token;
    UUID orgId;
    String email;
    String role;
    UUID invitedBy;
    Instant expiresAt;
    boolean used;
}

