package com.xpurt.billing.infra.persistence;

import com.xpurt.billing.domain.model.Invoice;
import com.xpurt.billing.domain.repository.InvoiceRepository;
import com.xpurt.billing.infra.persistence.entity.InvoiceEntity;
import com.xpurt.billing.infra.persistence.repository.InvoiceJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InvoiceRepositoryImpl implements InvoiceRepository {
    private final InvoiceJpaRepository jpaRepository;

    @Override
    public Optional<Invoice> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Invoice save(Invoice invoice) {
        InvoiceEntity entity = toEntity(invoice);
        InvoiceEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Invoice> findByOrgId(UUID orgId) {
        return jpaRepository.findByOrgId(orgId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Invoice> findBySubscriptionId(UUID subscriptionId) {
        return jpaRepository.findBySubscriptionId(subscriptionId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private Invoice toDomain(InvoiceEntity entity) {
        return Invoice.builder()
                .id(entity.getId())
                .orgId(entity.getOrgId())
                .subscriptionId(entity.getSubscriptionId())
                .invoiceNumber(entity.getInvoiceNumber())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .taxAmount(entity.getTaxAmount())
                .totalAmount(entity.getTotalAmount())
                .status(entity.getStatus() != null ? Invoice.InvoiceStatus.valueOf(entity.getStatus()) : null)
                .dueDate(entity.getDueDate())
                .paidAt(entity.getPaidAt())
                .paymentMethod(entity.getPaymentMethod())
                .paymentReference(entity.getPaymentReference())
                .lineItems(entity.getLineItems())
                .pdfUrl(entity.getPdfUrl())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private InvoiceEntity toEntity(Invoice invoice) {
        return InvoiceEntity.builder()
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

