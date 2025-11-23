package com.xpurt.billing.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Value
@Builder
public class Invoice {
    UUID id;
    UUID orgId;
    UUID subscriptionId;
    String invoiceNumber;
    Double amount;
    String currency;
    Double taxAmount;
    Double totalAmount;
    InvoiceStatus status;
    Instant dueDate;
    Instant paidAt;
    String paymentMethod;
    String paymentReference;
    List<Map<String, Object>> lineItems;
    String pdfUrl;
    Instant createdAt;
    Instant updatedAt;

    public enum InvoiceStatus {
        PENDING, PAID, FAILED, REFUNDED, CANCELLED
    }
}

