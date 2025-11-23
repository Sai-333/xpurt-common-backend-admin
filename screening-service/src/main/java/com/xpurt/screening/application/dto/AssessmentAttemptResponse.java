package com.xpurt.screening.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentAttemptResponse {
    private UUID id;
    private UUID assessmentId;
    private UUID jobApplicationId;
    private Instant startedAt;
    private Instant submittedAt;
    private Double score;
    private Double maxScore;
    private String status;
    private Map<String, Object> answers;
    private UUID gradedBy;
    private Instant gradedAt;
    private String feedback;
    private Instant createdAt;
    private Instant updatedAt;
}

