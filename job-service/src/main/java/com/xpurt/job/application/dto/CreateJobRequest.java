package com.xpurt.job.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateJobRequest {
    // orgId is set from path variable, not from request body
    private UUID orgId;

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    private String requirements;
    private String responsibilities;
    private String location;
    private String remoteType; // REMOTE, HYBRID, ONSITE
    private Integer salaryMin;
    private Integer salaryMax;
    private String currency;
    private String employmentType; // FULL_TIME, PART_TIME, etc.
    private List<String> tags;
    private List<UUID> requiredSkillIds;
}

