package com.xpurt.interview.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewResponse {
    private UUID id;
    private UUID jobApplicationId;
    private Integer roundNumber;
    private String type;
    private Instant scheduledAt;
    private Integer durationMinutes;
    private String joinUrl;
    private String meetingId;
    private UUID interviewerId;
    private String status;
    private String notes;
    private UUID createdBy;
    private Instant createdAt;
    private Instant updatedAt;
}

