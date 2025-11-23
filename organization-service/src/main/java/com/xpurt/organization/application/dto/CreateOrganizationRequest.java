package com.xpurt.organization.application.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrganizationRequest {
    @NotBlank(message = "Organization name is required")
    private String name;

    private String domain;
    private String website;
    private String industry;
    private String size; // STARTUP, SMALL, MEDIUM, LARGE, ENTERPRISE
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String logoUrl;
}

