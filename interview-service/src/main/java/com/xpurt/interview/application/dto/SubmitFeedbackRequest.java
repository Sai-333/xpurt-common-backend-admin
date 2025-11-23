package com.xpurt.interview.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitFeedbackRequest {
    // interviewerId is set from authenticated user in controller
    private UUID interviewerId;

    private Integer overallRating;
    private Integer technicalRating;
    private Integer communicationRating;
    private Integer culturalFitRating;
    private String strengths;
    private String weaknesses;
    private String recommendation; // STRONG_HIRE, HIRE, MAYBE, NO_HIRE
    private String comments;
}

