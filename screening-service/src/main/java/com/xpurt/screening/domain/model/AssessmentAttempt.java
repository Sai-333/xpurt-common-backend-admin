package com.xpurt.screening.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Value
@Builder
public class AssessmentAttempt {
    UUID id;
    UUID assessmentId;
    UUID jobApplicationId;
    Instant startedAt;
    Instant submittedAt;
    Double score;
    Double maxScore;
    AttemptStatus status;
    Map<String, Object> answers;
    UUID gradedBy;
    Instant gradedAt;
    String feedback;
    Instant createdAt;
    Instant updatedAt;

    public enum AttemptStatus {
        IN_PROGRESS, SUBMITTED, GRADED, PASSED, FAILED, EXPIRED
    }
}

