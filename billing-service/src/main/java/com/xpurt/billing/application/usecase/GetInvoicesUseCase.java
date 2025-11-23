package com.xpurt.billing.application.usecase;

import com.xpurt.billing.application.dto.InvoiceResponse;
import com.xpurt.billing.domain.model.Invoice;
import com.xpurt.billing.domain.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetInvoicesUseCase {
    private final InvoiceRepository invoiceRepository;

    public List<InvoiceResponse> execute(UUID orgId) {
        List<Invoice> invoices = invoiceRepository.findByOrgId(orgId);
        return invoices.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private InvoiceResponse toResponse(Invoice invoice) {
        return InvoiceResponse.builder()
                .id(invoice.getId())
                .orgId(invoice.getOrgId())
                .subscriptionId(invoice.getSubscriptionId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .amount(invoice.getAmount())
                .currency(invoice.getCurrency())
                .taxAmount(invoice.getTaxAmount())
                .totalAmount(invoice.getTotalAmount())
                .status(invoice.getStatus() != null ? invoice.getStatus().name() : null)
                .dueDate(invoice.getDueDate())
                .paidAt(invoice.getPaidAt())
                .paymentMethod(invoice.getPaymentMethod())
                .paymentReference(invoice.getPaymentReference())
                .lineItems(invoice.getLineItems())
                .pdfUrl(invoice.getPdfUrl())
                .createdAt(invoice.getCreatedAt())
                .updatedAt(invoice.getUpdatedAt())
                .build();
    }
}

