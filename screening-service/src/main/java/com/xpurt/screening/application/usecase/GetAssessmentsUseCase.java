package com.xpurt.screening.application.usecase;

import com.xpurt.screening.application.dto.AssessmentResponse;
import com.xpurt.screening.domain.model.Assessment;
import com.xpurt.screening.domain.repository.AssessmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetAssessmentsUseCase {
    private final AssessmentRepository assessmentRepository;

    public List<AssessmentResponse> execute(UUID orgId) {
        List<Assessment> assessments = assessmentRepository.findByOrgId(orgId);
        return assessments.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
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

