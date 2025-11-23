package com.xpurt.organization.application.usecase;

import com.xpurt.organization.application.dto.CreateOrganizationRequest;
import com.xpurt.organization.application.dto.OrganizationResponse;
import com.xpurt.organization.domain.model.OrgUser;
import com.xpurt.organization.domain.model.Organization;
import com.xpurt.organization.domain.repository.OrgUserRepository;
import com.xpurt.organization.domain.repository.OrganizationRepository;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateOrganizationUseCase {
    private final OrganizationRepository organizationRepository;
    private final OrgUserRepository orgUserRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public OrganizationResponse execute(CreateOrganizationRequest request, UUID createdBy) {
        Instant now = Instant.now();

        // Create organization
        Organization organization = Organization.builder()
                .id(UuidGenerator.generate())
                .name(request.getName())
                .domain(request.getDomain())
                .website(request.getWebsite())
                .industry(request.getIndustry())
                .size(request.getSize() != null ? Organization.OrganizationSize.valueOf(request.getSize()) : null)
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())
                .logoUrl(request.getLogoUrl())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Organization saved = organizationRepository.save(organization);

        // Create org_user entry for creator as OWNER
        OrgUser orgUser = OrgUser.builder()
                .id(UuidGenerator.generate())
                .orgId(saved.getId())
                .accountId(createdBy)
                .role(OrgUser.OrgRole.OWNER)
                .permissions(null)
                .invitedBy(null)
                .inviteToken(null)
                .inviteTokenExpiresAt(null)
                .seatConsumed(true) // Owner consumes a seat
                .invitedAt(null)
                .joinedAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();

        orgUserRepository.save(orgUser);

        // Publish domain event (if event class exists)
        // eventPublisher.publishEvent(new OrgCreatedEvent(...));

        return OrganizationResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .domain(saved.getDomain())
                .website(saved.getWebsite())
                .industry(saved.getIndustry())
                .size(saved.getSize() != null ? saved.getSize().name() : null)
                .address(saved.getAddress())
                .city(saved.getCity())
                .state(saved.getState())
                .country(saved.getCountry())
                .postalCode(saved.getPostalCode())
                .logoUrl(saved.getLogoUrl())
                .active(saved.isActive())
                .createdAt(saved.getCreatedAt())
                .updatedAt(saved.getUpdatedAt())
                .build();
    }
}

