package com.xpurt.screening.domain.repository;

import com.xpurt.screening.domain.model.AssessmentAssignment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssessmentAssignmentRepository {
    Optional<AssessmentAssignment> findById(UUID id);
    AssessmentAssignment save(AssessmentAssignment assignment);
    List<AssessmentAssignment> findByJobApplicationId(UUID jobApplicationId);
    Optional<AssessmentAssignment> findByAssessmentIdAndJobApplicationId(UUID assessmentId, UUID jobApplicationId);
}

