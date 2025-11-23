package com.xpurt.organization.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationResponse {
    private UUID id;
    private String name;
    private String domain;
    private String website;
    private String industry;
    private String size;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String logoUrl;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}

