package com.xpurt.organization.infra.persistence;

import com.xpurt.organization.domain.model.OrgUser;
import com.xpurt.organization.domain.repository.OrgUserRepository;
import com.xpurt.organization.infra.persistence.entity.OrgUserEntity;
import com.xpurt.organization.infra.persistence.repository.OrgUserJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrgUserRepositoryImpl implements OrgUserRepository {
    private final OrgUserJpaRepository jpaRepository;

    @Override
    public Optional<OrgUser> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<OrgUser> findByOrgIdAndAccountId(UUID orgId, UUID accountId) {
        return jpaRepository.findByOrgIdAndAccountId(orgId, accountId).map(this::toDomain);
    }

    @Override
    public Optional<OrgUser> findByInviteToken(String inviteToken) {
        return jpaRepository.findByInviteToken(inviteToken).map(this::toDomain);
    }

    @Override
    public List<OrgUser> findByOrgId(UUID orgId) {
        return jpaRepository.findAll().stream()
                .filter(entity -> entity.getOrgId().equals(orgId))
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public OrgUser save(OrgUser orgUser) {
        OrgUserEntity entity = toEntity(orgUser);
        OrgUserEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public boolean existsByOrgIdAndAccountId(UUID orgId, UUID accountId) {
        return jpaRepository.existsByOrgIdAndAccountId(orgId, accountId);
    }

    private OrgUser toDomain(OrgUserEntity entity) {
        return OrgUser.builder()
                .id(entity.getId())
                .orgId(entity.getOrgId())
                .accountId(entity.getAccountId())
                .role(OrgUser.OrgRole.valueOf(entity.getRole()))
                .permissions(entity.getPermissions())
                .invitedBy(entity.getInvitedBy())
                .inviteToken(entity.getInviteToken())
                .inviteTokenExpiresAt(entity.getInviteTokenExpiresAt())
                .seatConsumed(entity.isSeatConsumed())
                .invitedAt(entity.getInvitedAt())
                .joinedAt(entity.getJoinedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private OrgUserEntity toEntity(OrgUser orgUser) {
        return OrgUserEntity.builder()
                .id(orgUser.getId())
                .orgId(orgUser.getOrgId())
                .accountId(orgUser.getAccountId())
                .role(orgUser.getRole().name())
                .permissions(orgUser.getPermissions())
                .invitedBy(orgUser.getInvitedBy())
                .inviteToken(orgUser.getInviteToken())
                .inviteTokenExpiresAt(orgUser.getInviteTokenExpiresAt())
                .seatConsumed(orgUser.isSeatConsumed())
                .invitedAt(orgUser.getInvitedAt())
                .joinedAt(orgUser.getJoinedAt())
                .createdAt(orgUser.getCreatedAt())
                .updatedAt(orgUser.getUpdatedAt())
                .build();
    }
}

