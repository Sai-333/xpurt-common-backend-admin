package com.xpurt.billing.infra.persistence.repository;

import com.xpurt.billing.infra.persistence.entity.OrganizationSubscriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrganizationSubscriptionJpaRepository extends JpaRepository<OrganizationSubscriptionEntity, UUID> {
    Optional<OrganizationSubscriptionEntity> findByOrgId(UUID orgId);
}

