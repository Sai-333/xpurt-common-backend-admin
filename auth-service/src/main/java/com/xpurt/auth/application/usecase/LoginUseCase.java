package com.xpurt.auth.application.usecase;

import com.xpurt.auth.application.dto.LoginRequest;
import com.xpurt.auth.application.dto.AuthResponse;
import com.xpurt.auth.domain.model.Account;
import com.xpurt.auth.domain.repository.AccountRepository;
import com.xpurt.auth.domain.service.JwtService;
import com.xpurt.auth.domain.service.PasswordService;
import com.xpurt.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LoginUseCase {
    private final AccountRepository accountRepository;
    private final PasswordService passwordService;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public AuthResponse execute(LoginRequest request) {
        Account account = accountRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!account.isActive()) {
            throw new UnauthorizedException("Account is inactive");
        }

        if (!passwordService.verifyPassword(request.getPassword(), account.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        Map<String, Object> claims = new HashMap<>();
        String accessToken = jwtService.generateAccessToken(account, claims);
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

