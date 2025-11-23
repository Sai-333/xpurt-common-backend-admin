package com.xpurt.organization.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class Organization {
    UUID id;
    String name;
    String domain;
    String website;
    String industry;
    OrganizationSize size;
    String address;
    String city;
    String state;
    String country;
    String postalCode;
    String logoUrl;
    boolean active;
    Instant createdAt;
    Instant updatedAt;

    public enum OrganizationSize {
        STARTUP, SMALL, MEDIUM, LARGE, ENTERPRISE
    }
}

