package com.xpurt.auth.application.usecase;

import com.xpurt.auth.application.dto.AuthResponse;
import com.xpurt.auth.application.dto.RefreshTokenRequest;
import com.xpurt.auth.domain.model.Account;
import com.xpurt.auth.domain.repository.AccountRepository;
import com.xpurt.auth.domain.service.JwtService;
import com.xpurt.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RefreshTokenUseCase {
    private final AccountRepository accountRepository;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public AuthResponse execute(RefreshTokenRequest request) {
        if (!jwtService.validateToken(request.getRefreshToken())) {
            throw new UnauthorizedException("Invalid refresh token");
        }

        Map<String, Object> claims = jwtService.extractClaims(request.getRefreshToken());
        if (!"REFRESH".equals(claims.get("type"))) {
            throw new UnauthorizedException("Invalid token type");
        }

        String accountIdStr = (String) claims.get("sub");
        Account account = accountRepository.findById(java.util.UUID.fromString(accountIdStr))
                .orElseThrow(() -> new UnauthorizedException("Account not found"));

        if (!account.isActive()) {
            throw new UnauthorizedException("Account is inactive");
        }

        Map<String, Object> newClaims = new HashMap<>();
        String accessToken = jwtService.generateAccessToken(account, newClaims);
        String refreshToken = jwtService.generateRefreshToken(account.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accountId(account.getId())
                .email(account.getEmail())
                .type(account.getType().name())
                .build();
    }
}

