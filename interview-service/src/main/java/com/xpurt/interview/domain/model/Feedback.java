package com.xpurt.interview.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class Feedback {
    UUID id;
    UUID interviewId;
    UUID interviewerId;
    Integer overallRating;
    Integer technicalRating;
    Integer communicationRating;
    Integer culturalFitRating;
    String strengths;
    String weaknesses;
    Recommendation recommendation;
    String comments;
    Instant submittedAt;
    Instant createdAt;
    Instant updatedAt;

    public enum Recommendation {
        STRONG_HIRE, HIRE, MAYBE, NO_HIRE
    }
}

