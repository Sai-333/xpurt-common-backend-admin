package com.xpurt.interview.application.usecase;

import com.xpurt.interview.application.dto.InterviewResponse;
import com.xpurt.interview.domain.model.Interview;
import com.xpurt.interview.domain.repository.InterviewRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetInterviewUseCase {
    private final InterviewRepository interviewRepository;
    private final EntityManager entityManager;

    public InterviewResponse execute(UUID interviewId) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found"));
        return toResponse(interview);
    }

    public List<InterviewResponse> executeByApplicationId(UUID jobApplicationId) {
        List<Interview> interviews = interviewRepository.findByJobApplicationId(jobApplicationId);
        return interviews.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<InterviewResponse> executeByInterviewerId(UUID interviewerId) {
        List<Interview> interviews = interviewRepository.findByInterviewerId(interviewerId);
        return interviews.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<InterviewResponse> executeByAccountId(UUID accountId) {
        // Find interviews where:
        // 1. Account is assigned as interviewer, OR
        // 2. Account is the candidate (via job_application -> candidate_profile -> account_id)
        try {
            // First, try to find interviews where account is interviewer
            List<Interview> interviewerInterviews = interviewRepository.findByInterviewerId(accountId);
            
            // Then, find interviews for candidate's applications
            Query query = entityManager.createNativeQuery(
                "SELECT i.id FROM interview i " +
                "INNER JOIN job_application ja ON i.job_application_id = ja.id " +
                "INNER JOIN candidate_profile cp ON ja.candidate_profile_id = cp.id " +
                "WHERE cp.account_id = :accountId"
            );
            query.setParameter("accountId", accountId);
            @SuppressWarnings("unchecked")
            List<UUID> candidateInterviewIds = query.getResultList();
            
            // Combine both lists
            List<Interview> allInterviews = interviewerInterviews;
            for (UUID interviewId : candidateInterviewIds) {
                interviewRepository.findById(interviewId).ifPresent(interview -> {
                    if (!allInterviews.stream().anyMatch(i -> i.getId().equals(interview.getId()))) {
                        allInterviews.add(interview);
                    }
                });
            }
            
            return allInterviews.stream()
                    .map(this::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // Fallback to interviewer-only if query fails
            return executeByInterviewerId(accountId);
        }
    }

    private InterviewResponse toResponse(Interview interview) {
        return InterviewResponse.builder()
                .id(interview.getId())
                .jobApplicationId(interview.getJobApplicationId())
                .roundNumber(interview.getRoundNumber())
                .type(interview.getType() != null ? interview.getType().name() : null)
                .scheduledAt(interview.getScheduledAt())
                .durationMinutes(interview.getDurationMinutes())
                .joinUrl(interview.getJoinUrl())
                .meetingId(interview.getMeetingId())
                .interviewerId(interview.getInterviewerId())
                .status(interview.getStatus() != null ? interview.getStatus().name() : null)
                .notes(interview.getNotes())
                .createdBy(interview.getCreatedBy())
                .createdAt(interview.getCreatedAt())
                .updatedAt(interview.getUpdatedAt())
                .build();
    }
}

