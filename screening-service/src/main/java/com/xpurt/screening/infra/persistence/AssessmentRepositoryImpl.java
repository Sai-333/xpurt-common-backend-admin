package com.xpurt.screening.infra.persistence;

import com.xpurt.screening.domain.model.Assessment;
import com.xpurt.screening.domain.repository.AssessmentRepository;
import com.xpurt.screening.infra.persistence.entity.AssessmentEntity;
import com.xpurt.screening.infra.persistence.repository.AssessmentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AssessmentRepositoryImpl implements AssessmentRepository {
    private final AssessmentJpaRepository jpaRepository;

    @Override
    public Optional<Assessment> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Assessment save(Assessment assessment) {
        AssessmentEntity entity = toEntity(assessment);
        AssessmentEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Assessment> findByOrgId(UUID orgId) {
        return jpaRepository.findByOrgId(orgId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private Assessment toDomain(AssessmentEntity entity) {
        return Assessment.builder()
                .id(entity.getId())
                .orgId(entity.getOrgId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .type(entity.getType() != null ? Assessment.AssessmentType.valueOf(entity.getType()) : null)
                .durationMinutes(entity.getDurationMinutes())
                .passingScore(entity.getPassingScore())
                .questions(entity.getQuestions())
                .autoGrade(entity.getAutoGrade())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private AssessmentEntity toEntity(Assessment assessment) {
        return AssessmentEntity.builder()
                .id(assessment.getId())
                .orgId(assessment.getOrgId())
                .title(assessment.getTitle())
                .description(assessment.getDescription())
                .type(assessment.getType() != null ? assessment.getType().name() : null)
                .durationMinutes(assessment.getDurationMinutes())
                .passingScore(assessment.getPassingScore())
                .questions(assessment.getQuestions())
                .autoGrade(assessment.getAutoGrade())
                .createdBy(assessment.getCreatedBy())
                .createdAt(assessment.getCreatedAt())
                .updatedAt(assessment.getUpdatedAt())
                .build();
    }
}

