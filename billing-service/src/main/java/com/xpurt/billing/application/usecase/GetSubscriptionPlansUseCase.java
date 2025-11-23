package com.xpurt.billing.application.usecase;

import com.xpurt.billing.application.dto.SubscriptionPlanResponse;
import com.xpurt.billing.domain.model.SubscriptionPlan;
import com.xpurt.billing.domain.repository.SubscriptionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetSubscriptionPlansUseCase {
    private final SubscriptionPlanRepository planRepository;

    public List<SubscriptionPlanResponse> execute() {
        List<SubscriptionPlan> plans = planRepository.findAllActive();
        return plans.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private SubscriptionPlanResponse toResponse(SubscriptionPlan plan) {
        return SubscriptionPlanResponse.builder()
                .id(plan.getId())
                .name(plan.getName())
                .description(plan.getDescription())
                .planType(plan.getPlanType() != null ? plan.getPlanType().name() : null)
                .pricePerSeatMonthly(plan.getPricePerSeatMonthly())
                .currency(plan.getCurrency())
                .seatMin(plan.getSeatMin())
                .seatMax(plan.getSeatMax())
                .features(plan.getFeatures())
                .active(plan.getActive())
                .createdAt(plan.getCreatedAt())
                .updatedAt(plan.getUpdatedAt())
                .build();
    }
}

