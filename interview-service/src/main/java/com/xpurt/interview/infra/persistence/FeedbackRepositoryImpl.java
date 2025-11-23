package com.xpurt.interview.infra.persistence;

import com.xpurt.interview.domain.model.Feedback;
import com.xpurt.interview.domain.repository.FeedbackRepository;
import com.xpurt.interview.infra.persistence.entity.FeedbackEntity;
import com.xpurt.interview.infra.persistence.repository.FeedbackJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class FeedbackRepositoryImpl implements FeedbackRepository {
    private final FeedbackJpaRepository jpaRepository;

    @Override
    public Optional<Feedback> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Feedback save(Feedback feedback) {
        FeedbackEntity entity = toEntity(feedback);
        FeedbackEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Feedback> findByInterviewId(UUID interviewId) {
        return jpaRepository.findByInterviewId(interviewId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Feedback> findByInterviewerId(UUID interviewerId) {
        return jpaRepository.findByInterviewerId(interviewerId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private Feedback toDomain(FeedbackEntity entity) {
        return Feedback.builder()
                .id(entity.getId())
                .interviewId(entity.getInterviewId())
                .interviewerId(entity.getInterviewerId())
                .overallRating(entity.getOverallRating())
                .technicalRating(entity.getTechnicalRating())
                .communicationRating(entity.getCommunicationRating())
                .culturalFitRating(entity.getCulturalFitRating())
                .strengths(entity.getStrengths())
                .weaknesses(entity.getWeaknesses())
                .recommendation(entity.getRecommendation() != null ? Feedback.Recommendation.valueOf(entity.getRecommendation()) : null)
                .comments(entity.getComments())
                .submittedAt(entity.getSubmittedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private FeedbackEntity toEntity(Feedback feedback) {
        return FeedbackEntity.builder()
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

