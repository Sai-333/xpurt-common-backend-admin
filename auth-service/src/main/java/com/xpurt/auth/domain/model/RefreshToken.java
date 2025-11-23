package com.xpurt.auth.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class RefreshToken {
    UUID id;
    UUID accountId;
    String token;
    Instant expiresAt;
    boolean revoked;
    Instant createdAt;
}

