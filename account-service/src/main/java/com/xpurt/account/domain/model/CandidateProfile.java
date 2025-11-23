package com.xpurt.account.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Value
@Builder
public class CandidateProfile {
    UUID id;
    UUID accountId;
    String firstName;
    String lastName;
    String resumeUrl;
    Map<String, Object> resumeParsed;
    String bio;
    String location;
    List<String> preferredLocations;
    RemotePreference remotePreference;
    Integer salaryMin;
    Integer salaryMax;
    String currency;
    Instant createdAt;
    Instant updatedAt;

    public enum RemotePreference {
        REMOTE_ONLY, HYBRID, ONSITE_ONLY, FLEXIBLE
    }
}

