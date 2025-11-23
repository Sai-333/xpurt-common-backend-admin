package com.xpurt.interview.application.dto;

import jakarta.validation.constraints.NotNull;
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
public class ScheduleInterviewRequest {
    // jobApplicationId is set from path variable, not request body
    private UUID jobApplicationId;

    private Integer roundNumber;
    private String type; // PHONE, VIDEO, ONSITE, TECHNICAL, BEHAVIORAL, FINAL

    @NotNull
    private Instant scheduledAt;

    private Integer durationMinutes;
    private UUID interviewerId;
    private String notes;
}

