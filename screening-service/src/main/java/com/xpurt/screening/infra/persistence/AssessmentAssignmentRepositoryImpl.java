package com.xpurt.screening.infra.persistence;

import com.xpurt.screening.domain.model.AssessmentAssignment;
import com.xpurt.screening.domain.repository.AssessmentAssignmentRepository;
import com.xpurt.screening.infra.persistence.entity.AssessmentAssignmentEntity;
import com.xpurt.screening.infra.persistence.repository.AssessmentAssignmentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AssessmentAssignmentRepositoryImpl implements AssessmentAssignmentRepository {
    private final AssessmentAssignmentJpaRepository jpaRepository;

    @Override
    public Optional<AssessmentAssignment> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public AssessmentAssignment save(AssessmentAssignment assignment) {
        AssessmentAssignmentEntity entity = toEntity(assignment);
        AssessmentAssignmentEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<AssessmentAssignment> findByJobApplicationId(UUID jobApplicationId) {
        return jpaRepository.findByJobApplicationId(jobApplicationId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<AssessmentAssignment> findByAssessmentIdAndJobApplicationId(UUID assessmentId, UUID jobApplicationId) {
        return jpaRepository.findByAssessmentIdAndJobApplicationId(assessmentId, jobApplicationId).map(this::toDomain);
    }

    private AssessmentAssignment toDomain(AssessmentAssignmentEntity entity) {
        return AssessmentAssignment.builder()
                .id(entity.getId())
                .assessmentId(entity.getAssessmentId())
                .jobApplicationId(entity.getJobApplicationId())
                .required(entity.getRequired())
                .assignedBy(entity.getAssignedBy())
                .assignedAt(entity.getAssignedAt())
                .deadline(entity.getDeadline())
                .build();
    }

    private AssessmentAssignmentEntity toEntity(AssessmentAssignment assignment) {
        return AssessmentAssignmentEntity.builder()
                .id(assignment.getId())
                .assessmentId(assignment.getAssessmentId())
                .jobApplicationId(assignment.getJobApplicationId())
                .required(assignment.getRequired())
                .assignedBy(assignment.getAssignedBy())
                .assignedAt(assignment.getAssignedAt())
                .deadline(assignment.getDeadline())
                .build();
    }
}

