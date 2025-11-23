package com.xpurt.auth.domain.service;

import com.xpurt.auth.domain.model.Account;

import java.util.Map;
import java.util.UUID;

public interface JwtService {
    String generateAccessToken(Account account, Map<String, Object> claims);
    String generateRefreshToken(UUID accountId);
    boolean validateToken(String token);
    UUID extractAccountId(String token);
    Map<String, Object> extractClaims(String token);
}

