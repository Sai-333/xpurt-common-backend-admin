package com.xpurt.screening.domain.repository;

import com.xpurt.screening.domain.model.AssessmentAttempt;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssessmentAttemptRepository {
    Optional<AssessmentAttempt> findById(UUID id);
    AssessmentAttempt save(AssessmentAttempt attempt);
    List<AssessmentAttempt> findByAssessmentId(UUID assessmentId);
    List<AssessmentAttempt> findByJobApplicationId(UUID jobApplicationId);
    Optional<AssessmentAttempt> findByAssessmentIdAndJobApplicationId(UUID assessmentId, UUID jobApplicationId);
}

