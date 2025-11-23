package com.xpurt.billing.application.usecase;

import com.xpurt.billing.application.dto.SubscriptionResponse;
import com.xpurt.billing.domain.model.OrganizationSubscription;
import com.xpurt.billing.domain.repository.OrganizationSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetSubscriptionUseCase {
    private final OrganizationSubscriptionRepository subscriptionRepository;

    public SubscriptionResponse execute(UUID orgId) {
        OrganizationSubscription subscription = subscriptionRepository.findByOrgId(orgId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
        return toResponse(subscription);
    }

    private SubscriptionResponse toResponse(OrganizationSubscription subscription) {
        return SubscriptionResponse.builder()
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

