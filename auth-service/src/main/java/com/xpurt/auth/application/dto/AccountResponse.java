package com.xpurt.auth.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse {
    private UUID accountId;
    private String email;
    private String phone;
    private String type;
    private Boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}

