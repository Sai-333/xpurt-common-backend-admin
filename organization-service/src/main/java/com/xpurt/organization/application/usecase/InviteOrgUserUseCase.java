package com.xpurt.organization.application.usecase;

import com.xpurt.organization.application.dto.InviteOrgUserRequest;
import com.xpurt.organization.application.dto.InviteOrgUserResponse;
import com.xpurt.organization.domain.model.OrgUser;
import com.xpurt.organization.domain.repository.OrgUserRepository;
import com.xpurt.organization.domain.service.InviteTokenService;
import com.xpurt.common.event.DomainEvent;
import com.xpurt.common.event.OrgUserInvitedEvent;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InviteOrgUserUseCase {
    private final OrgUserRepository orgUserRepository;
    private final InviteTokenService inviteTokenService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public InviteOrgUserResponse execute(InviteOrgUserRequest request, UUID invitedBy) {
        if (orgUserRepository.existsByOrgIdAndAccountId(request.getOrgId(), request.getAccountId())) {
            throw new com.xpurt.common.exception.ValidationException("User already exists in organization");
        }

        String inviteToken = inviteTokenService.generateToken(
                request.getOrgId(),
                request.getEmail(),
                request.getRole(),
                invitedBy
        );

        Instant now = Instant.now();
        OrgUser orgUser = OrgUser.builder()
                .id(UuidGenerator.generate())
                .orgId(request.getOrgId())
                .accountId(request.getAccountId())
                .role(OrgUser.OrgRole.valueOf(request.getRole()))
                .permissions(request.getPermissions())
                .invitedBy(invitedBy)
                .inviteToken(inviteToken)
                .inviteTokenExpiresAt(inviteTokenService.getExpirationTime())
                .seatConsumed(false)
                .invitedAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();

        OrgUser saved = orgUserRepository.save(orgUser);

        // Publish domain event
        eventPublisher.publishEvent(new OrgUserInvitedEvent(
                UuidGenerator.generate(),
                Instant.now(),
                saved.getOrgId(),
                saved.getAccountId(),
                saved.getInviteToken(),
                request.getEmail()
        ));

        return InviteOrgUserResponse.builder()
                .orgUserId(saved.getId())
                .inviteToken(saved.getInviteToken())
                .expiresAt(saved.getInviteTokenExpiresAt())
                .build();
    }
}

