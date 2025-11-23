package com.xpurt.organization.domain.repository;

import com.xpurt.organization.domain.model.OrgUser;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrgUserRepository {
    Optional<OrgUser> findById(UUID id);
    Optional<OrgUser> findByOrgIdAndAccountId(UUID orgId, UUID accountId);
    Optional<OrgUser> findByInviteToken(String inviteToken);
    List<OrgUser> findByOrgId(UUID orgId);
    OrgUser save(OrgUser orgUser);
    boolean existsByOrgIdAndAccountId(UUID orgId, UUID accountId);
}

