package com.xpurt.common.infra.adapters.payment;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentService {
    PaymentResult processPayment(String invoiceId, BigDecimal amount, String currency, Map<String, Object> metadata);
    PaymentResult refundPayment(String paymentId, BigDecimal amount);
    PaymentStatus getPaymentStatus(String paymentId);
}

