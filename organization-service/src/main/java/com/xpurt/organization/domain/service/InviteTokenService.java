package com.xpurt.organization.domain.service;

import java.time.Instant;
import java.util.UUID;

public interface InviteTokenService {
    String generateToken(UUID orgId, String email, String role, UUID invitedBy);
    boolean validateToken(String token);
    Instant getExpirationTime();
}

