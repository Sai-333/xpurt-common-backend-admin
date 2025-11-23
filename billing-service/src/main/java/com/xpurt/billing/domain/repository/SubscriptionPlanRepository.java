package com.xpurt.billing.domain.repository;

import com.xpurt.billing.domain.model.SubscriptionPlan;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionPlanRepository {
    Optional<SubscriptionPlan> findById(UUID id);
    SubscriptionPlan save(SubscriptionPlan plan);
    List<SubscriptionPlan> findAllActive();
}

