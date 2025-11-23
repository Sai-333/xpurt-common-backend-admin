package com.xpurt.notification.application.usecase;

import com.xpurt.notification.application.dto.NotificationResponse;
import com.xpurt.notification.domain.model.Notification;
import com.xpurt.notification.domain.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetNotificationsUseCase {
    private final NotificationRepository notificationRepository;

    public Page<NotificationResponse> execute(UUID accountId, Boolean unreadOnly, String type, Pageable pageable) {
        Page<Notification> notifications;
        
        if (unreadOnly != null && unreadOnly) {
            notifications = notificationRepository.findByAccountIdAndRead(accountId, false, pageable);
        } else if (type != null && !type.isEmpty()) {
            notifications = notificationRepository.findByAccountIdAndType(accountId, type, pageable);
        } else {
            notifications = notificationRepository.findByAccountId(accountId, pageable);
        }
        
        return notifications.map(this::toResponse);
    }

    private NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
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

