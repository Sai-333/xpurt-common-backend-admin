package com.xpurt.organization.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InviteOrgUserRequest {
    @NotNull
    private UUID orgId;

    @NotNull
    private UUID accountId;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String role; // OWNER, ADMIN, HR_MANAGER, etc.

    private Map<String, Object> permissions;
}

