package com.xpurt.screening.application.dto;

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
public class AssessmentResponse {
    private UUID id;
    private UUID orgId;
    private String title;
    private String description;
    private String type;
    private Integer durationMinutes;
    private Double passingScore;
    private List<Map<String, Object>> questions;
    private Boolean autoGrade;
    private UUID createdBy;
    private Instant createdAt;
    private Instant updatedAt;
}

