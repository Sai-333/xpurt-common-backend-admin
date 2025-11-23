package com.xpurt.notification.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Value
@Builder
public class Notification {
    UUID id;
    UUID accountId;
    NotificationType type;
    String title;
    String message;
    Map<String, Object> data;
    Boolean read;
    Instant readAt;
    List<String> sentVia;
    Instant createdAt;

    public enum NotificationType {
        APPLICATION_STATUS, INTERVIEW_SCHEDULED, ASSESSMENT_ASSIGNED, MESSAGE, SYSTEM, BILLING
    }
}

