package com.xpurt.billing.infra.persistence;

import com.xpurt.billing.domain.model.SubscriptionPlan;
import com.xpurt.billing.domain.repository.SubscriptionPlanRepository;
import com.xpurt.billing.infra.persistence.entity.SubscriptionPlanEntity;
import com.xpurt.billing.infra.persistence.repository.SubscriptionPlanJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SubscriptionPlanRepositoryImpl implements SubscriptionPlanRepository {
    private final SubscriptionPlanJpaRepository jpaRepository;

    @Override
    public Optional<SubscriptionPlan> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public SubscriptionPlan save(SubscriptionPlan plan) {
        SubscriptionPlanEntity entity = toEntity(plan);
        SubscriptionPlanEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<SubscriptionPlan> findAllActive() {
        return jpaRepository.findByActiveTrue().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private SubscriptionPlan toDomain(SubscriptionPlanEntity entity) {
        return SubscriptionPlan.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .planType(entity.getPlanType() != null ? SubscriptionPlan.PlanType.valueOf(entity.getPlanType()) : null)
                .pricePerSeatMonthly(entity.getPricePerSeatMonthly())
                .currency(entity.getCurrency())
                .seatMin(entity.getSeatMin())
                .seatMax(entity.getSeatMax())
                .features(entity.getFeatures())
                .active(entity.getActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private SubscriptionPlanEntity toEntity(SubscriptionPlan plan) {
        return SubscriptionPlanEntity.builder()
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

