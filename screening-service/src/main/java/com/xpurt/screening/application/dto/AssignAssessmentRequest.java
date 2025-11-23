package com.xpurt.screening.application.dto;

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
public class AssignAssessmentRequest {
    @NotNull
    private UUID assessmentId;

    private Boolean required;
    private Instant deadline;
}

