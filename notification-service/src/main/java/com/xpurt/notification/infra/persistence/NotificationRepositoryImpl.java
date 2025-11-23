package com.xpurt.notification.infra.persistence;

import com.xpurt.notification.domain.model.Notification;
import com.xpurt.notification.domain.repository.NotificationRepository;
import com.xpurt.notification.infra.persistence.entity.NotificationEntity;
import com.xpurt.notification.infra.persistence.repository.NotificationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NotificationRepositoryImpl implements NotificationRepository {
    private final NotificationJpaRepository jpaRepository;

    @Override
    public Optional<Notification> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Page<Notification> findByAccountId(UUID accountId, Pageable pageable) {
        return jpaRepository.findByAccountId(accountId, pageable).map(this::toDomain);
    }

    @Override
    public Page<Notification> findByAccountIdAndRead(UUID accountId, Boolean read, Pageable pageable) {
        return jpaRepository.findByAccountIdAndRead(accountId, read, pageable).map(this::toDomain);
    }

    @Override
    public Page<Notification> findByAccountIdAndType(UUID accountId, String type, Pageable pageable) {
        return jpaRepository.findByAccountIdAndType(accountId, type, pageable).map(this::toDomain);
    }

    @Override
    public Notification save(Notification notification) {
        NotificationEntity entity = toEntity(notification);
        NotificationEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public long countUnreadByAccountId(UUID accountId) {
        return jpaRepository.countUnreadByAccountId(accountId);
    }

    private Notification toDomain(NotificationEntity entity) {
        return Notification.builder()
                .id(entity.getId())
                .accountId(entity.getAccountId())
                .type(entity.getType() != null ? Notification.NotificationType.valueOf(entity.getType()) : null)
                .title(entity.getTitle())
                .message(entity.getMessage())
                .data(entity.getData())
                .read(entity.getRead())
                .readAt(entity.getReadAt())
                .sentVia(entity.getSentVia())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private NotificationEntity toEntity(Notification notification) {
        return NotificationEntity.builder()
                .id(notification.getId())
                .accountId(notification.getAccountId())
                .type(notification.getType() != null ? notification.getType().name() : null)
                .title(notification.getTitle())
                .message(notification.getMessage())
                .data(notification.getData())
                .read(notification.getRead())
                .readAt(notification.getReadAt())
                .sentVia(notification.getSentVia())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}

