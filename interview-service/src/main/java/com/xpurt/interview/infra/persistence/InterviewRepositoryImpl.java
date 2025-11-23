package com.xpurt.interview.infra.persistence;

import com.xpurt.interview.domain.model.Interview;
import com.xpurt.interview.domain.repository.InterviewRepository;
import com.xpurt.interview.infra.persistence.entity.InterviewEntity;
import com.xpurt.interview.infra.persistence.repository.InterviewJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InterviewRepositoryImpl implements InterviewRepository {
    private final InterviewJpaRepository jpaRepository;

    @Override
    public Optional<Interview> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Interview save(Interview interview) {
        InterviewEntity entity = toEntity(interview);
        InterviewEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Interview> findByJobApplicationId(UUID jobApplicationId) {
        return jpaRepository.findByJobApplicationId(jobApplicationId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Interview> findByInterviewerId(UUID interviewerId) {
        return jpaRepository.findByInterviewerId(interviewerId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private Interview toDomain(InterviewEntity entity) {
        return Interview.builder()
                .id(entity.getId())
                .jobApplicationId(entity.getJobApplicationId())
                .roundNumber(entity.getRoundNumber())
                .type(entity.getType() != null ? Interview.InterviewType.valueOf(entity.getType()) : null)
                .scheduledAt(entity.getScheduledAt())
                .durationMinutes(entity.getDurationMinutes())
                .joinUrl(entity.getJoinUrl())
                .meetingId(entity.getMeetingId())
                .interviewerId(entity.getInterviewerId())
                .status(entity.getStatus() != null ? Interview.InterviewStatus.valueOf(entity.getStatus()) : Interview.InterviewStatus.SCHEDULED)
                .notes(entity.getNotes())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private InterviewEntity toEntity(Interview interview) {
        return InterviewEntity.builder()
                .id(interview.getId())
                .jobApplicationId(interview.getJobApplicationId())
                .roundNumber(interview.getRoundNumber())
                .type(interview.getType() != null ? interview.getType().name() : null)
                .scheduledAt(interview.getScheduledAt())
                .durationMinutes(interview.getDurationMinutes())
                .joinUrl(interview.getJoinUrl())
                .meetingId(interview.getMeetingId())
                .interviewerId(interview.getInterviewerId())
                .status(interview.getStatus() != null ? interview.getStatus().name() : "SCHEDULED")
                .notes(interview.getNotes())
                .createdBy(interview.getCreatedBy())
                .createdAt(interview.getCreatedAt())
                .updatedAt(interview.getUpdatedAt())
                .build();
    }
}

