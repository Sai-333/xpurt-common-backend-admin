package com.xpurt.billing.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Value
@Builder
public class Payment {
    UUID id;
    UUID invoiceId;
    Double amount;
    String currency;
    String paymentMethod;
    PaymentProvider provider;
    String providerTransactionId;
    PaymentStatus status;
    String failureReason;
    Map<String, Object> metadata;
    Instant processedAt;
    Instant createdAt;
    Instant updatedAt;

    public enum PaymentProvider {
        STRIPE, RAZORPAY, MANUAL
    }

    public enum PaymentStatus {
        PENDING, SUCCESS, FAILED, REFUNDED
    }
}

