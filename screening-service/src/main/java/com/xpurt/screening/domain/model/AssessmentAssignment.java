package com.xpurt.screening.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class AssessmentAssignment {
    UUID id;
    UUID assessmentId;
    UUID jobApplicationId;
    Boolean required;
    UUID assignedBy;
    Instant assignedAt;
    Instant deadline;
}

