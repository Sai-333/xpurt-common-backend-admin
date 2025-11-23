package com.xpurt.auth.application.usecase;

import com.xpurt.auth.application.dto.RegisterRequest;
import com.xpurt.auth.application.dto.AuthResponse;
import com.xpurt.auth.domain.model.Account;
import com.xpurt.auth.domain.model.AccountType;
import com.xpurt.auth.domain.repository.AccountRepository;
import com.xpurt.auth.domain.service.JwtService;
import com.xpurt.auth.domain.service.PasswordService;
import com.xpurt.common.exception.ValidationException;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RegisterUseCase {
    private final AccountRepository accountRepository;
    private final PasswordService passwordService;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse execute(RegisterRequest request) {
        if (accountRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("Email already registered");
        }

        String passwordHash = passwordService.hashPassword(request.getPassword());
        Instant now = Instant.now();

        Account account = Account.builder()
                .id(UuidGenerator.generate())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordHash)
                .type(AccountType.valueOf(request.getType()))
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Account saved = accountRepository.save(account);

        Map<String, Object> claims = new HashMap<>();
        String accessToken = jwtService.generateAccessToken(saved, claims);
        String refreshToken = jwtService.generateRefreshToken(saved.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accountId(saved.getId())
                .email(saved.getEmail())
                .type(saved.getType().name())
                .build();
    }
}

