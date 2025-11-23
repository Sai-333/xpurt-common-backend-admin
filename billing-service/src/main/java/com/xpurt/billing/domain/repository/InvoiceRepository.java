package com.xpurt.billing.domain.repository;

import com.xpurt.billing.domain.model.Invoice;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository {
    Optional<Invoice> findById(UUID id);
    Invoice save(Invoice invoice);
    List<Invoice> findByOrgId(UUID orgId);
    List<Invoice> findBySubscriptionId(UUID subscriptionId);
}

