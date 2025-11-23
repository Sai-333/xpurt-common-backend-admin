package com.xpurt.interview.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class Interview {
    UUID id;
    UUID jobApplicationId;
    Integer roundNumber;
    InterviewType type;
    Instant scheduledAt;
    Integer durationMinutes;
    String joinUrl;
    String meetingId;
    UUID interviewerId;
    InterviewStatus status;
    String notes;
    UUID createdBy;
    Instant createdAt;
    Instant updatedAt;

    public enum InterviewType {
        PHONE, VIDEO, ONSITE, TECHNICAL, BEHAVIORAL, FINAL
    }

    public enum InterviewStatus {
        SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW, RESCHEDULED
    }
}

