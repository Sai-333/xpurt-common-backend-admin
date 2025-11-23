package com.xpurt.billing.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceResponse {
    private UUID id;
    private UUID orgId;
    private UUID subscriptionId;
    private String invoiceNumber;
    private Double amount;
    private String currency;
    private Double taxAmount;
    private Double totalAmount;
    private String status;
    private Instant dueDate;
    private Instant paidAt;
    private String paymentMethod;
    private String paymentReference;
    private List<Map<String, Object>> lineItems;
    private String pdfUrl;
    private Instant createdAt;
    private Instant updatedAt;
}

