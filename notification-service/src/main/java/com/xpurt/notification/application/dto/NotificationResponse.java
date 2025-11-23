package com.xpurt.notification.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private UUID id;
    private UUID accountId;
    private String type;
    private String title;
    private String message;
    private Map<String, Object> data;
    private Boolean read;
    private Instant readAt;
    private List<String> sentVia;
    private Instant createdAt;
}

