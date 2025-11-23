package com.xpurt.notification.adapter.rest;

import com.xpurt.notification.application.dto.NotificationResponse;
import com.xpurt.notification.application.usecase.GetNotificationsUseCase;
import com.xpurt.notification.application.usecase.MarkNotificationReadUseCase;
import com.xpurt.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final GetNotificationsUseCase getNotificationsUseCase;
    private final MarkNotificationReadUseCase markReadUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getNotifications(
            @RequestParam(required = false) Boolean unreadOnly,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID accountId = (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationResponse> response = getNotificationsUseCase.execute(accountId, unreadOnly, type, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable UUID id) {
        UUID accountId = (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        markReadUseCase.execute(id, accountId);
        return ResponseEntity.ok(ApiResponse.success(null, "Notification marked as read"));
    }
}

