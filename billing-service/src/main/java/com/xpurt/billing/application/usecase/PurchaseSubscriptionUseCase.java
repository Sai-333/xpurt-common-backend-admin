package com.xpurt.billing.application.usecase;

import com.xpurt.billing.application.dto.PurchaseSubscriptionRequest;
import com.xpurt.billing.application.dto.SubscriptionResponse;
import com.xpurt.billing.domain.model.OrganizationSubscription;
import com.xpurt.billing.domain.model.SubscriptionPlan;
import com.xpurt.billing.domain.repository.OrganizationSubscriptionRepository;
import com.xpurt.billing.domain.repository.SubscriptionPlanRepository;
import com.xpurt.common.infra.adapters.payment.PaymentService;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PurchaseSubscriptionUseCase {
    private final OrganizationSubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;
    private final PaymentService paymentService;

    @Transactional
    public SubscriptionResponse execute(UUID orgId, PurchaseSubscriptionRequest request) {
        // Verify plan exists
        SubscriptionPlan plan = planRepository.findById(request.getPlanId())
                .orElseThrow(() -> new RuntimeException("Subscription plan not found"));

        // Check if org already has subscription
        if (subscriptionRepository.findByOrgId(orgId).isPresent()) {
            throw new RuntimeException("Organization already has a subscription");
        }

        Instant now = Instant.now();
        int periodMonths = getPeriodMonths(request.getBillingCycle());
        // Convert to ZonedDateTime to add months, then back to Instant
        ZonedDateTime zonedNow = ZonedDateTime.ofInstant(now, java.time.ZoneId.systemDefault());
        ZonedDateTime zonedEnd = zonedNow.plusMonths(periodMonths);
        Instant periodEnd = zonedEnd.toInstant();

        OrganizationSubscription subscription = OrganizationSubscription.builder()
                .id(UuidGenerator.generate())
                .orgId(orgId)
                .planId(request.getPlanId())
                .seatsPurchased(request.getSeatsPurchased())
                .seatsUsed(1) // Owner consumes 1 seat
                .billingCycle(request.getBillingCycle() != null ? OrganizationSubscription.BillingCycle.valueOf(request.getBillingCycle()) : OrganizationSubscription.BillingCycle.MONTHLY)
                .status(OrganizationSubscription.SubscriptionStatus.ACTIVE)
                .currentPeriodStart(now)
                .currentPeriodEnd(periodEnd)
                .createdAt(now)
                .updatedAt(now)
                .build();

        // Mock payment processing
        double totalAmount = plan.getPricePerSeatMonthly() * request.getSeatsPurchased() * periodMonths;
        java.math.BigDecimal amount = java.math.BigDecimal.valueOf(totalAmount);
        java.util.Map<String, Object> metadata = new java.util.HashMap<>();
        metadata.put("orgId", orgId.toString());
        metadata.put("planId", request.getPlanId().toString());
        metadata.put("seatsPurchased", request.getSeatsPurchased());
        
        var paymentResult = paymentService.processPayment("subscription_" + orgId, amount, plan.getCurrency(), metadata);
        
        if (paymentResult.getStatus() != com.xpurt.common.infra.adapters.payment.PaymentStatus.SUCCESS) {
            throw new RuntimeException("Payment failed: " + paymentResult.getFailureReason());
        }

        OrganizationSubscription saved = subscriptionRepository.save(subscription);
        return toResponse(saved);
    }

    private int getPeriodMonths(String billingCycle) {
        if (billingCycle == null) return 1;
        return switch (billingCycle) {
            case "QUARTERLY" -> 3;
            case "YEARLY" -> 12;
            default -> 1; // MONTHLY
        };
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

