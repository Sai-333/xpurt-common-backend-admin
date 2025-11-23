package com.xpurt.billing.infra.persistence;

import com.xpurt.billing.domain.model.OrganizationSubscription;
import com.xpurt.billing.domain.repository.OrganizationSubscriptionRepository;
import com.xpurt.billing.infra.persistence.entity.OrganizationSubscriptionEntity;
import com.xpurt.billing.infra.persistence.repository.OrganizationSubscriptionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrganizationSubscriptionRepositoryImpl implements OrganizationSubscriptionRepository {
    private final OrganizationSubscriptionJpaRepository jpaRepository;

    @Override
    public Optional<OrganizationSubscription> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<OrganizationSubscription> findByOrgId(UUID orgId) {
        return jpaRepository.findByOrgId(orgId).map(this::toDomain);
    }

    @Override
    public OrganizationSubscription save(OrganizationSubscription subscription) {
        OrganizationSubscriptionEntity entity = toEntity(subscription);
        OrganizationSubscriptionEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    private OrganizationSubscription toDomain(OrganizationSubscriptionEntity entity) {
        return OrganizationSubscription.builder()
                .id(entity.getId())
                .orgId(entity.getOrgId())
                .planId(entity.getPlanId())
                .seatsPurchased(entity.getSeatsPurchased())
                .seatsUsed(entity.getSeatsUsed())
                .billingCycle(entity.getBillingCycle() != null ? OrganizationSubscription.BillingCycle.valueOf(entity.getBillingCycle()) : null)
                .status(entity.getStatus() != null ? OrganizationSubscription.SubscriptionStatus.valueOf(entity.getStatus()) : null)
                .currentPeriodStart(entity.getCurrentPeriodStart())
                .currentPeriodEnd(entity.getCurrentPeriodEnd())
                .trialEnd(entity.getTrialEnd())
                .cancelledAt(entity.getCancelledAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private OrganizationSubscriptionEntity toEntity(OrganizationSubscription subscription) {
        return OrganizationSubscriptionEntity.builder()
                .id(subscription.getId())
                .orgId(subscription.getOrgId())
                .planId(subscription.getPlanId())
                .seatsPurchased(subscription.getSeatsPurchased())
                .seatsUsed(subscription.getSeatsUsed())
                .billingCycle(subscription.getBillingCycle() != null ? subscription.getBillingCycle().name() : null)
                .status(subscription.getStatus() != null ? subscription.getStatus().name() : null)
                .currentPeriodStart(subscription.getCurrentPeriodStart())
                .currentPeriodEnd(subscription.getCurrentPeriodEnd())
                .trialEnd(subscription.getTrialEnd())
                .cancelledAt(subscription.getCancelledAt())
                .createdAt(subscription.getCreatedAt())
                .updatedAt(subscription.getUpdatedAt())
                .build();
    }
}

