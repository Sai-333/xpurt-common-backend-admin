package com.xpurt.screening.domain.repository;

import com.xpurt.screening.domain.model.Assessment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssessmentRepository {
    Optional<Assessment> findById(UUID id);
    Assessment save(Assessment assessment);
    List<Assessment> findByOrgId(UUID orgId);
}

