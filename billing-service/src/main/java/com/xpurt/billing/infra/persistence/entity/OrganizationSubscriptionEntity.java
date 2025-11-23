package com.xpurt.billing.infra.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "organization_subscription")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationSubscriptionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "org_id", nullable = false, unique = true)
    private UUID orgId;

    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @Column(name = "seats_purchased", nullable = false)
    private Integer seatsPurchased;

    @Column(name = "seats_used", nullable = false)
    private Integer seatsUsed;

    @Column(name = "billing_cycle", nullable = false)
    private String billingCycle;

    @Column(nullable = false)
    private String status;

    @Column(name = "current_period_start", nullable = false)
    private Instant currentPeriodStart;

    @Column(name = "current_period_end", nullable = false)
    private Instant currentPeriodEnd;

    @Column(name = "trial_end")
    private Instant trialEnd;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (updatedAt == null) {
            updatedAt = Instant.now();
        }
        if (seatsPurchased == null) {
            seatsPurchased = 1;
        }
        if (seatsUsed == null) {
            seatsUsed = 0;
        }
        if (billingCycle == null) {
            billingCycle = "MONTHLY";
        }
        if (status == null) {
            status = "ACTIVE";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}

