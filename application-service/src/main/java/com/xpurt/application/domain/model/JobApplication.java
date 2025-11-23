package com.xpurt.application.domain.model;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class JobApplication {
    UUID id;
    UUID jobPostingId;
    UUID candidateProfileId;
    String resumeUrl;
    String coverLetter;
    ApplicationStatus status;
    BigDecimal overallScore;
    String notes;
    Instant appliedAt;
    Instant updatedAt;

    public enum ApplicationStatus {
        APPLIED, SCREENING, SHORTLISTED, ASSESSMENT, INTERVIEW, OFFERED, HIRED, REJECTED, WITHDRAWN
    }
}

