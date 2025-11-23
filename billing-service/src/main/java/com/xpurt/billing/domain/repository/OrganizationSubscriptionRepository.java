package com.xpurt.billing.domain.repository;

import com.xpurt.billing.domain.model.OrganizationSubscription;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationSubscriptionRepository {
    Optional<OrganizationSubscription> findById(UUID id);
    Optional<OrganizationSubscription> findByOrgId(UUID orgId);
    OrganizationSubscription save(OrganizationSubscription subscription);
}

