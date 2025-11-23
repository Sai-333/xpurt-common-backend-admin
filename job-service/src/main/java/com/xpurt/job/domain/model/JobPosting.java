package com.xpurt.job.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class JobPosting {
    UUID id;
    UUID orgId;
    String title;
    String description;
    String requirements;
    String responsibilities;
    String location;
    RemoteType remoteType;
    Integer salaryMin;
    Integer salaryMax;
    String currency;
    EmploymentType employmentType;
    JobStatus status;
    Instant publishedAt;
    Instant closedAt;
    List<String> tags;
    UUID createdBy;
    Instant createdAt;
    Instant updatedAt;

    public enum RemoteType {
        REMOTE, HYBRID, ONSITE
    }

    public enum EmploymentType {
        FULL_TIME, PART_TIME, CONTRACT, INTERNSHIP
    }

    public enum JobStatus {
        DRAFT, PUBLISHED, CLOSED, ARCHIVED
    }
}

