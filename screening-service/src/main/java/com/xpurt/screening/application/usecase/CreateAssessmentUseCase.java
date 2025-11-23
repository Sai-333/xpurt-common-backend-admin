package com.xpurt.screening.application.usecase;

import com.xpurt.screening.application.dto.AssessmentResponse;
import com.xpurt.screening.application.dto.CreateAssessmentRequest;
import com.xpurt.screening.domain.model.Assessment;
import com.xpurt.screening.domain.repository.AssessmentRepository;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateAssessmentUseCase {
    private final AssessmentRepository assessmentRepository;

    @Transactional
    public AssessmentResponse execute(CreateAssessmentRequest request, UUID createdBy) {
        Instant now = Instant.now();

        Assessment assessment = Assessment.builder()
                .id(UuidGenerator.generate())
                .orgId(request.getOrgId())
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType() != null ? Assessment.AssessmentType.valueOf(request.getType()) : null)
                .durationMinutes(request.getDurationMinutes())
                .passingScore(request.getPassingScore())
                .questions(request.getQuestions())
                .autoGrade(request.getAutoGrade() != null ? request.getAutoGrade() : false)
                .createdBy(createdBy)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Assessment saved = assessmentRepository.save(assessment);
        return toResponse(saved);
    }

    private AssessmentResponse toResponse(Assessment assessment) {
        return AssessmentResponse.builder()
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

