package com.xpurt.auth.domain.repository;

import com.xpurt.auth.domain.model.Account;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {
    Optional<Account> findById(UUID id);
    Optional<Account> findByEmail(String email);
    Account save(Account account);
    boolean existsByEmail(String email);
}

