package com.xpurt.billing.infra.persistence.repository;

import com.xpurt.billing.infra.persistence.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InvoiceJpaRepository extends JpaRepository<InvoiceEntity, UUID> {
    List<InvoiceEntity> findByOrgId(UUID orgId);
    List<InvoiceEntity> findBySubscriptionId(UUID subscriptionId);
}

