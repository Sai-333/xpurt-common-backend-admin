package com.xpurt.screening.infra.persistence;

import com.xpurt.screening.domain.model.AssessmentAttempt;
import com.xpurt.screening.domain.repository.AssessmentAttemptRepository;
import com.xpurt.screening.infra.persistence.entity.AssessmentAttemptEntity;
import com.xpurt.screening.infra.persistence.repository.AssessmentAttemptJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AssessmentAttemptRepositoryImpl implements AssessmentAttemptRepository {
    private final AssessmentAttemptJpaRepository jpaRepository;

    @Override
    public Optional<AssessmentAttempt> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public AssessmentAttempt save(AssessmentAttempt attempt) {
        AssessmentAttemptEntity entity = toEntity(attempt);
        AssessmentAttemptEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<AssessmentAttempt> findByAssessmentId(UUID assessmentId) {
        return jpaRepository.findByAssessmentId(assessmentId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<AssessmentAttempt> findByJobApplicationId(UUID jobApplicationId) {
        return jpaRepository.findByJobApplicationId(jobApplicationId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<AssessmentAttempt> findByAssessmentIdAndJobApplicationId(UUID assessmentId, UUID jobApplicationId) {
        return jpaRepository.findByAssessmentIdAndJobApplicationId(assessmentId, jobApplicationId).map(this::toDomain);
    }

    private AssessmentAttempt toDomain(AssessmentAttemptEntity entity) {
        return AssessmentAttempt.builder()
                .id(entity.getId())
                .assessmentId(entity.getAssessmentId())
                .jobApplicationId(entity.getJobApplicationId())
                .startedAt(entity.getStartedAt())
                .submittedAt(entity.getSubmittedAt())
                .score(entity.getScore())
                .maxScore(entity.getMaxScore())
                .status(entity.getStatus() != null ? AssessmentAttempt.AttemptStatus.valueOf(entity.getStatus()) : AssessmentAttempt.AttemptStatus.IN_PROGRESS)
                .answers(entity.getAnswers())
                .gradedBy(entity.getGradedBy())
                .gradedAt(entity.getGradedAt())
                .feedback(entity.getFeedback())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private AssessmentAttemptEntity toEntity(AssessmentAttempt attempt) {
        return AssessmentAttemptEntity.builder()
                .id(attempt.getId())
                .assessmentId(attempt.getAssessmentId())
                .jobApplicationId(attempt.getJobApplicationId())
                .startedAt(attempt.getStartedAt())
                .submittedAt(attempt.getSubmittedAt())
                .score(attempt.getScore())
                .maxScore(attempt.getMaxScore())
                .status(attempt.getStatus() != null ? attempt.getStatus().name() : "IN_PROGRESS")
                .answers(attempt.getAnswers())
                .gradedBy(attempt.getGradedBy())
                .gradedAt(attempt.getGradedAt())
                .feedback(attempt.getFeedback())
                .createdAt(attempt.getCreatedAt())
                .updatedAt(attempt.getUpdatedAt())
                .build();
    }
}

