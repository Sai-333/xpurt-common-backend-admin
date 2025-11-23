package com.xpurt.common.infra.adapters.payment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Service
public class StripePaymentService implements PaymentService {
    @Value("${payment.stripe.secret-key:}")
    private String secretKey;

    @Override
    public PaymentResult processPayment(String invoiceId, BigDecimal amount, String currency, Map<String, Object> metadata) {
        // TODO: Implement Stripe payment processing
        log.info("Processing payment via Stripe for invoice {}: {} {}", invoiceId, amount, currency);
        // Mock implementation for now
        return PaymentResult.builder()
                .paymentId("mock_payment_" + System.currentTimeMillis())
                .providerTransactionId("stripe_mock_" + System.currentTimeMillis())
                .status(PaymentStatus.SUCCESS)
                .amount(amount)
                .currency(currency)
                .build();
    }

    @Override
    public PaymentResult refundPayment(String paymentId, BigDecimal amount) {
        // TODO: Implement Stripe refund
        log.info("Processing refund via Stripe for payment {}: {}", paymentId, amount);
        return PaymentResult.builder()
                .paymentId(paymentId)
                .status(PaymentStatus.REFUNDED)
                .amount(amount)
                .build();
    }

    @Override
    public PaymentStatus getPaymentStatus(String paymentId) {
        // TODO: Implement Stripe status check
        log.info("Checking payment status via Stripe for payment {}", paymentId);
        return PaymentStatus.SUCCESS;
    }
}

