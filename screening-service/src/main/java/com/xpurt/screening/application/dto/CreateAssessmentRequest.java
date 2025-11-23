package com.xpurt.screening.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAssessmentRequest {
    @NotNull
    private UUID orgId;

    @NotBlank
    private String title;

    private String description;

    @NotBlank
    private String type; // CODING, MCQ, ESSAY, PRACTICAL, BEHAVIORAL

    private Integer durationMinutes;
    private Double passingScore;
    private List<Map<String, Object>> questions;
    private Boolean autoGrade;
}

