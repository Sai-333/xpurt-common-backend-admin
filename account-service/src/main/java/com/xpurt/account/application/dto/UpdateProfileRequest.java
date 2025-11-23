package com.xpurt.account.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    private String firstName;
    private String lastName;
    private String bio;
    private String location;
    private List<String> preferredLocations;
    private String remotePreference;
    private Integer salaryMin;
    private Integer salaryMax;
    private String currency;
}

