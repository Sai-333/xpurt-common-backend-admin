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
public class FeedbackResponse {
    private UUID id;
    private UUID interviewId;
    private UUID interviewerId;
    private Integer overallRating;
    private Integer technicalRating;
    private Integer communicationRating;
    private Integer culturalFitRating;
    private String strengths;
    private String weaknesses;
    private String recommendation;
    private String comments;
    private Instant submittedAt;
    private Instant createdAt;
    private Instant updatedAt;
}

