package com.xpurt.account.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateProfileResponse {
    private UUID id;
    private UUID accountId;
    private String firstName;
    private String lastName;
    private String resumeUrl;
    private Map<String, Object> resumeParsed;
    private String bio;
    private String location;
    private List<String> preferredLocations;
    private String remotePreference;
    private Integer salaryMin;
    private Integer salaryMax;
    private String currency;
    private Instant createdAt;
    private Instant updatedAt;
}

