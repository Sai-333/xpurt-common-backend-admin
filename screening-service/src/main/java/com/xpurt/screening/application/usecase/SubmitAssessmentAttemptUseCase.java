package com.xpurt.screening.application.usecase;

import com.xpurt.screening.application.dto.AssessmentAttemptResponse;
import com.xpurt.screening.application.dto.SubmitAttemptRequest;
import com.xpurt.screening.domain.model.Assessment;
import com.xpurt.screening.domain.model.AssessmentAttempt;
import com.xpurt.screening.domain.repository.AssessmentAttemptRepository;
import com.xpurt.screening.domain.repository.AssessmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubmitAssessmentAttemptUseCase {
    private final AssessmentAttemptRepository attemptRepository;
    private final AssessmentRepository assessmentRepository;

    @Transactional
    public AssessmentAttemptResponse execute(UUID attemptId, SubmitAttemptRequest request) {
        AssessmentAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        if (attempt.getStatus() != AssessmentAttempt.AttemptStatus.IN_PROGRESS) {
            throw new RuntimeException("Attempt is not in progress");
        }

        Assessment assessment = assessmentRepository.findById(attempt.getAssessmentId())
                .orElseThrow(() -> new RuntimeException("Assessment not found"));

        Instant now = Instant.now();
        Double score = null;
        AssessmentAttempt.AttemptStatus newStatus = AssessmentAttempt.AttemptStatus.SUBMITTED;

        // Auto-grade if enabled
        if (assessment.getAutoGrade() != null && assessment.getAutoGrade()) {
            score = autoGrade(assessment, request.getAnswers());
            newStatus = score >= assessment.getPassingScore() 
                    ? AssessmentAttempt.AttemptStatus.PASSED 
                    : AssessmentAttempt.AttemptStatus.FAILED;
        }

        AssessmentAttempt updated = AssessmentAttempt.builder()
                .id(attempt.getId())
                .assessmentId(attempt.getAssessmentId())
                .jobApplicationId(attempt.getJobApplicationId())
                .startedAt(attempt.getStartedAt())
                .submittedAt(now)
                .score(score)
                .maxScore(attempt.getMaxScore())
                .status(newStatus)
                .answers(request.getAnswers())
                .gradedBy(assessment.getAutoGrade() ? attempt.getGradedBy() : null)
                .gradedAt(assessment.getAutoGrade() ? now : null)
                .feedback(attempt.getFeedback())
                .createdAt(attempt.getCreatedAt())
                .updatedAt(now)
                .build();

        AssessmentAttempt saved = attemptRepository.save(updated);
        return toResponse(saved);
    }

    private Double autoGrade(Assessment assessment, java.util.Map<String, Object> answers) {
        if (assessment.getQuestions() == null || answers == null) {
            return 0.0;
        }

        double totalScore = 0.0;
        for (var question : assessment.getQuestions()) {
            String questionId = question.get("id") != null ? question.get("id").toString() : null;
            if (questionId == null) continue;

            Object correctAnswer = question.get("correctAnswer");
            Object userAnswer = answers.get(questionId);

            if (correctAnswer != null && correctAnswer.equals(userAnswer)) {
                Object points = question.get("points");
                double pointsValue = points instanceof Number ? ((Number) points).doubleValue() : 1.0;
                totalScore += pointsValue;
            }
        }
        return totalScore;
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

