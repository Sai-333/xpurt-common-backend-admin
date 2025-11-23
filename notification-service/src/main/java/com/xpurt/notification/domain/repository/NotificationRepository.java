package com.xpurt.notification.domain.repository;

import com.xpurt.notification.domain.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository {
    Optional<Notification> findById(UUID id);
    Page<Notification> findByAccountId(UUID accountId, Pageable pageable);
    Page<Notification> findByAccountIdAndRead(UUID accountId, Boolean read, Pageable pageable);
    Page<Notification> findByAccountIdAndType(UUID accountId, String type, Pageable pageable);
    Notification save(Notification notification);
    long countUnreadByAccountId(UUID accountId);
}

