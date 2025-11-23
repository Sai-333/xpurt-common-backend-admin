package com.xpurt.organization.adapter.rest;

import com.xpurt.common.dto.ApiResponse;
import com.xpurt.organization.application.dto.CreateOrganizationRequest;
import com.xpurt.organization.application.dto.InviteOrgUserRequest;
import com.xpurt.organization.application.dto.InviteOrgUserResponse;
import com.xpurt.organization.application.dto.OrganizationResponse;
import com.xpurt.organization.application.usecase.CreateOrganizationUseCase;
import com.xpurt.organization.application.usecase.InviteOrgUserUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/orgs")
@RequiredArgsConstructor
public class OrganizationController {

    private final CreateOrganizationUseCase createOrganizationUseCase;
    private final InviteOrgUserUseCase inviteOrgUserUseCase;

    @PostMapping
    public ResponseEntity<ApiResponse<OrganizationResponse>> createOrganization(
            @Valid @RequestBody CreateOrganizationRequest request) {
        UUID accountId = (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        OrganizationResponse response = createOrganizationUseCase.execute(request, accountId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Organization created successfully"));
    }

    @PostMapping("/{orgId}/invite")
    public ResponseEntity<ApiResponse<InviteOrgUserResponse>> inviteUser(
            @PathVariable UUID orgId,
            @Valid @RequestBody InviteOrgUserRequest request) {
        UUID accountId = (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        request.setOrgId(orgId);
        InviteOrgUserResponse response = inviteOrgUserUseCase.execute(request, accountId);
        return ResponseEntity.ok(ApiResponse.success(response, "User invited successfully"));
    }
}

