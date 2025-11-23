package com.xpurt.interview.application.usecase;

import com.xpurt.interview.application.dto.FeedbackResponse;
import com.xpurt.interview.application.dto.SubmitFeedbackRequest;
import com.xpurt.interview.domain.model.Feedback;
import com.xpurt.interview.domain.model.Interview;
import com.xpurt.interview.domain.repository.FeedbackRepository;
import com.xpurt.interview.domain.repository.InterviewRepository;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubmitFeedbackUseCase {
    private final FeedbackRepository feedbackRepository;
    private final InterviewRepository interviewRepository;

    @Transactional
    public FeedbackResponse execute(UUID interviewId, SubmitFeedbackRequest request) {
        // Verify interview exists
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found"));

        // Verify interviewer matches
        if (interview.getInterviewerId() != null && !interview.getInterviewerId().equals(request.getInterviewerId())) {
            throw new RuntimeException("Interviewer ID does not match");
        }

        Instant now = Instant.now();
        Feedback feedback = Feedback.builder()
                .id(UuidGenerator.generate())
                .interviewId(interviewId)
                .interviewerId(request.getInterviewerId())
                .overallRating(request.getOverallRating())
                .technicalRating(request.getTechnicalRating())
                .communicationRating(request.getCommunicationRating())
                .culturalFitRating(request.getCulturalFitRating())
                .strengths(request.getStrengths())
                .weaknesses(request.getWeaknesses())
                .recommendation(request.getRecommendation() != null ? Feedback.Recommendation.valueOf(request.getRecommendation()) : null)
                .comments(request.getComments())
                .submittedAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Feedback saved = feedbackRepository.save(feedback);
        return toResponse(saved);
    }

    private FeedbackResponse toResponse(Feedback feedback) {
        return FeedbackResponse.builder()
                .id(feedback.getId())
                .interviewId(feedback.getInterviewId())
                .interviewerId(feedback.getInterviewerId())
                .overallRating(feedback.getOverallRating())
                .technicalRating(feedback.getTechnicalRating())
                .communicationRating(feedback.getCommunicationRating())
                .culturalFitRating(feedback.getCulturalFitRating())
                .strengths(feedback.getStrengths())
                .weaknesses(feedback.getWeaknesses())
                .recommendation(feedback.getRecommendation() != null ? feedback.getRecommendation().name() : null)
                .comments(feedback.getComments())
                .submittedAt(feedback.getSubmittedAt())
                .createdAt(feedback.getCreatedAt())
                .updatedAt(feedback.getUpdatedAt())
                .build();
    }
}

