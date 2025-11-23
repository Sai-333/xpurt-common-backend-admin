package com.xpurt.auth.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class Account {
    UUID id;
    String email;
    String phone;
    String passwordHash;
    AccountType type;
    boolean active;
    Instant createdAt;
    Instant updatedAt;
}

