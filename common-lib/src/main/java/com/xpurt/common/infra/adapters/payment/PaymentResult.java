package com.xpurt.common.infra.adapters.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResult {
    private String paymentId;
    private String providerTransactionId;
    private PaymentStatus status;
    private BigDecimal amount;
    private String currency;
    private String failureReason;
}

