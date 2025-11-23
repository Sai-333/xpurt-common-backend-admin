package com.xpurt.job.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {
    private UUID id;
    private UUID orgId;
    private String title;
    private String description;
    private String requirements;
    private String responsibilities;
    private String location;
    private String remoteType;
    private Integer salaryMin;
    private Integer salaryMax;
    private String currency;
    private String employmentType;
    private String status;
    private Instant publishedAt;
    private List<String> tags;
    private Instant createdAt;
    private Instant updatedAt;
}

