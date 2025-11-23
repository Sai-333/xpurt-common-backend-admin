package com.xpurt.auth.infra.persistence;

import com.xpurt.auth.domain.model.Account;
import com.xpurt.auth.domain.model.AccountType;
import com.xpurt.auth.domain.repository.AccountRepository;
import com.xpurt.auth.infra.persistence.entity.AccountEntity;
import com.xpurt.auth.infra.persistence.repository.AccountJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AccountRepositoryImpl implements AccountRepository {
    private final AccountJpaRepository jpaRepository;

    @Override
    public Optional<Account> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public Account save(Account account) {
        AccountEntity entity = toEntity(account);
        AccountEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    private Account toDomain(AccountEntity entity) {
        return Account.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .passwordHash(entity.getPasswordHash())
                .type(AccountType.valueOf(entity.getType().name()))
                .active(entity.isActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private AccountEntity toEntity(Account account) {
        return AccountEntity.builder()
                .id(account.getId())
                .email(account.getEmail())
                .phone(account.getPhone())
                .passwordHash(account.getPasswordHash())
                .type(AccountEntity.AccountType.valueOf(account.getType().name()))
                .active(account.isActive())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}

