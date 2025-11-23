package com.xpurt.auth.application.usecase;

import com.xpurt.auth.application.dto.AccountResponse;
import com.xpurt.auth.application.dto.UpdateMeRequest;
import com.xpurt.auth.domain.model.Account;
import com.xpurt.auth.domain.repository.AccountRepository;
import com.xpurt.common.exception.NotFoundException;
import com.xpurt.common.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateMeUseCase {
    private final AccountRepository accountRepository;

    @Transactional
    public AccountResponse execute(UUID accountId, UpdateMeRequest request) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Account not found"));

        if (request.getEmail() != null && !request.getEmail().equals(account.getEmail())) {
            if (accountRepository.existsByEmail(request.getEmail())) {
                throw new ValidationException("Email already in use");
            }
            // Email change would trigger verification in production
        }

        Account updated = Account.builder()
                .id(account.getId())
                .email(request.getEmail() != null ? request.getEmail() : account.getEmail())
                .phone(request.getPhone() != null ? request.getPhone() : account.getPhone())
                .passwordHash(account.getPasswordHash())
                .type(account.getType())
                .active(account.isActive())
                .createdAt(account.getCreatedAt())
                .updatedAt(Instant.now())
                .build();

        Account saved = accountRepository.save(updated);

        return AccountResponse.builder()
                .accountId(saved.getId())
                .email(saved.getEmail())
                .phone(saved.getPhone())
                .type(saved.getType().name())
                .active(saved.isActive())
                .createdAt(saved.getCreatedAt())
                .updatedAt(saved.getUpdatedAt())
                .build();
    }
}

