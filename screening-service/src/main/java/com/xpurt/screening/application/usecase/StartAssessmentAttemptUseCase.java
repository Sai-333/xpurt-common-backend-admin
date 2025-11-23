package com.xpurt.screening.application.usecase;

import com.xpurt.screening.application.dto.AssessmentAttemptResponse;
import com.xpurt.screening.domain.model.Assessment;
import com.xpurt.screening.domain.model.AssessmentAttempt;
import com.xpurt.screening.domain.model.AssessmentAssignment;
import com.xpurt.screening.domain.repository.AssessmentAttemptRepository;
import com.xpurt.screening.domain.repository.AssessmentAssignmentRepository;
import com.xpurt.screening.domain.repository.AssessmentRepository;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StartAssessmentAttemptUseCase {
    private final AssessmentAttemptRepository attemptRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentAssignmentRepository assignmentRepository;

    @Transactional
    public AssessmentAttemptResponse execute(UUID assessmentId, UUID jobApplicationId) {
        // Verify assessment exists
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new RuntimeException("Assessment not found"));

        // Verify assignment exists
        AssessmentAssignment assignment = assignmentRepository
                .findByAssessmentIdAndJobApplicationId(assessmentId, jobApplicationId)
                .orElseThrow(() -> new RuntimeException("Assessment not assigned to this application"));

        // Check if attempt already exists
        if (attemptRepository.findByAssessmentIdAndJobApplicationId(assessmentId, jobApplicationId).isPresent()) {
            throw new RuntimeException("Attempt already started");
        }

        Instant now = Instant.now();
        AssessmentAttempt attempt = AssessmentAttempt.builder()
                .id(UuidGenerator.generate())
                .assessmentId(assessmentId)
                .jobApplicationId(jobApplicationId)
                .startedAt(now)
                .status(AssessmentAttempt.AttemptStatus.IN_PROGRESS)
                .maxScore(calculateMaxScore(assessment))
                .createdAt(now)
                .updatedAt(now)
                .build();

        AssessmentAttempt saved = attemptRepository.save(attempt);
        return toResponse(saved);
    }

    private Double calculateMaxScore(Assessment assessment) {
        if (assessment.getQuestions() == null) {
            return 0.0;
        }
        return assessment.getQuestions().stream()
                .mapToDouble(q -> {
                    Object points = q.get("points");
                    return points instanceof Number ? ((Number) points).doubleValue() : 1.0;
                })
                .sum();
    }

    private AssessmentAttemptResponse toResponse(AssessmentAttempt attempt) {
        return AssessmentAttemptResponse.builder()
                .id(attempt.getId())
                .assessmentId(attempt.getAssessmentId())
                .jobApplicationId(attempt.getJobApplicationId())
                .startedAt(attempt.getStartedAt())
                .submittedAt(attempt.getSubmittedAt())
                .score(attempt.getScore())
                .maxScore(attempt.getMaxScore())
                .status(attempt.getStatus() != null ? attempt.getStatus().name() : null)
                .answers(attempt.getAnswers())
                .gradedBy(attempt.getGradedBy())
                .gradedAt(attempt.getGradedAt())
                .feedback(attempt.getFeedback())
                .createdAt(attempt.getCreatedAt())
                .updatedAt(attempt.getUpdatedAt())
                .build();
    }
}

