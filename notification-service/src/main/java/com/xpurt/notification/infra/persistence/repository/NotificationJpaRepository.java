package com.xpurt.notification.infra.persistence.repository;

import com.xpurt.notification.infra.persistence.entity.NotificationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface NotificationJpaRepository extends JpaRepository<NotificationEntity, UUID> {
    Page<NotificationEntity> findByAccountId(UUID accountId, Pageable pageable);
    Page<NotificationEntity> findByAccountIdAndRead(UUID accountId, Boolean read, Pageable pageable);
    Page<NotificationEntity> findByAccountIdAndType(UUID accountId, String type, Pageable pageable);
    
    @Query("SELECT COUNT(n) FROM NotificationEntity n WHERE n.accountId = :accountId AND n.read = false")
    long countUnreadByAccountId(@Param("accountId") UUID accountId);
}

