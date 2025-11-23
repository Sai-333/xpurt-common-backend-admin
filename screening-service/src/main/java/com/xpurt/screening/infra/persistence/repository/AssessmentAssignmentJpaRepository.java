package com.xpurt.screening.infra.persistence.repository;

import com.xpurt.screening.infra.persistence.entity.AssessmentAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssessmentAssignmentJpaRepository extends JpaRepository<AssessmentAssignmentEntity, UUID> {
    List<AssessmentAssignmentEntity> findByJobApplicationId(UUID jobApplicationId);
    Optional<AssessmentAssignmentEntity> findByAssessmentIdAndJobApplicationId(UUID assessmentId, UUID jobApplicationId);
}

