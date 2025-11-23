package com.xpurt.screening.infra.persistence.repository;

import com.xpurt.screening.infra.persistence.entity.AssessmentAttemptEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssessmentAttemptJpaRepository extends JpaRepository<AssessmentAttemptEntity, UUID> {
    List<AssessmentAttemptEntity> findByAssessmentId(UUID assessmentId);
    List<AssessmentAttemptEntity> findByJobApplicationId(UUID jobApplicationId);
    Optional<AssessmentAttemptEntity> findByAssessmentIdAndJobApplicationId(UUID assessmentId, UUID jobApplicationId);
}

