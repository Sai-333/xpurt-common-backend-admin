package com.xpurt.organization.infra.persistence.repository;

import com.xpurt.organization.infra.persistence.entity.OrgUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrgUserJpaRepository extends JpaRepository<OrgUserEntity, UUID> {
    Optional<OrgUserEntity> findByOrgIdAndAccountId(UUID orgId, UUID accountId);
    Optional<OrgUserEntity> findByInviteToken(String inviteToken);
    boolean existsByOrgIdAndAccountId(UUID orgId, UUID accountId);
}

