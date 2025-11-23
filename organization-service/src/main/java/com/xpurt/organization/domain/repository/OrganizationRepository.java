package com.xpurt.organization.domain.repository;

import com.xpurt.organization.domain.model.Organization;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository {
    Optional<Organization> findById(UUID id);
    Organization save(Organization organization);
}

