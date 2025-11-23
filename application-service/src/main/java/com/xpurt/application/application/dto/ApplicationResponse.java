package com.xpurt.application.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationResponse {
    private UUID id;
    private UUID jobPostingId;
    private UUID candidateProfileId;
    private String resumeUrl;
    private String coverLetter;
    private String status;
    private BigDecimal overallScore;
    private String notes;
    private Instant appliedAt;
    private Instant updatedAt;
}

