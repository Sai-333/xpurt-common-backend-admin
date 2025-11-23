package com.xpurt.auth.application.usecase;

import com.xpurt.auth.application.dto.AccountResponse;
import com.xpurt.auth.domain.model.Account;
import com.xpurt.auth.domain.repository.AccountRepository;
import com.xpurt.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetMeUseCase {
    private final AccountRepository accountRepository;

    @Transactional(readOnly = true)
    public AccountResponse execute(UUID accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Account not found"));

        return AccountResponse.builder()
                .accountId(account.getId())
                .email(account.getEmail())
                .phone(account.getPhone())
                .type(account.getType().name())
                .active(account.isActive())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}

