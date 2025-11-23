package com.xpurt.screening.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Value
@Builder
public class Assessment {
    UUID id;
    UUID orgId;
    String title;
    String description;
    AssessmentType type;
    Integer durationMinutes;
    Double passingScore;
    List<Map<String, Object>> questions;
    Boolean autoGrade;
    UUID createdBy;
    Instant createdAt;
    Instant updatedAt;

    public enum AssessmentType {
        CODING, MCQ, ESSAY, PRACTICAL, BEHAVIORAL
    }
}

