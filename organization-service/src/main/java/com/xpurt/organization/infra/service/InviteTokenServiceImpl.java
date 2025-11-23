package com.xpurt.organization.infra.service;

import com.xpurt.organization.domain.service.InviteTokenService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;

@Service
public class InviteTokenServiceImpl implements InviteTokenService {
    private static final int TOKEN_EXPIRATION_DAYS = 7;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateToken(UUID orgId, String email, String role, UUID invitedBy) {
        try {
            String data = orgId.toString() + ":" + email + ":" + role + ":" + invitedBy.toString() + ":" + Instant.now().toEpochMilli();
            byte[] randomBytes = new byte[32];
            secureRandom.nextBytes(randomBytes);
            String randomPart = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
            
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((data + randomPart).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash) + "." + randomPart.substring(0, 16);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate invite token", e);
        }
    }

    @Override
    public boolean validateToken(String token) {
        return token != null && token.length() > 20 && token.contains(".");
    }

    @Override
    public Instant getExpirationTime() {
        return Instant.now().plus(TOKEN_EXPIRATION_DAYS, ChronoUnit.DAYS);
    }
}

