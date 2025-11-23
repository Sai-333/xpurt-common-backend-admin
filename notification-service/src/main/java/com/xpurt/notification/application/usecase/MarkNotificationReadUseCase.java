package com.xpurt.notification.application.usecase;

import com.xpurt.notification.domain.model.Notification;
import com.xpurt.notification.domain.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MarkNotificationReadUseCase {
    private final NotificationRepository notificationRepository;

    @Transactional
    public void execute(UUID notificationId, UUID accountId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        if (!notification.getAccountId().equals(accountId)) {
            throw new RuntimeException("Notification does not belong to this account");
        }

        Notification updated = Notification.builder()
                .id(notification.getId())
                .accountId(notification.getAccountId())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .data(notification.getData())
                .read(true)
                .readAt(Instant.now())
                .sentVia(notification.getSentVia())
                .createdAt(notification.getCreatedAt())
                .build();

        notificationRepository.save(updated);
    }
}

