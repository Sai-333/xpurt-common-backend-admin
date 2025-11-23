package com.xpurt.interview.application.usecase;

import com.xpurt.interview.application.dto.InterviewResponse;
import com.xpurt.interview.application.dto.ScheduleInterviewRequest;
import com.xpurt.interview.domain.model.Interview;
import com.xpurt.interview.domain.repository.InterviewRepository;
import com.xpurt.common.infra.adapters.video.VideoConferenceService;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleInterviewUseCase {
    private final InterviewRepository interviewRepository;
    private final VideoConferenceService videoConferenceService;

    @Transactional
    public InterviewResponse execute(ScheduleInterviewRequest request, UUID createdBy) {
        Instant now = Instant.now();

        // Generate meeting link if video interview
        String joinUrl = null;
        String meetingId = null;
        if ("VIDEO".equals(request.getType())) {
            try {
                int duration = request.getDurationMinutes() != null ? request.getDurationMinutes() : 60;
                var meetingDetails = videoConferenceService.createMeeting(
                        "Interview",
                        request.getScheduledAt(),
                        duration
                );
                joinUrl = meetingDetails.getJoinUrl();
                meetingId = meetingDetails.getMeetingId();
            } catch (Exception e) {
                log.warn("Failed to create video meeting, continuing without it", e);
            }
        }

        Interview interview = Interview.builder()
                .id(UuidGenerator.generate())
                .jobApplicationId(request.getJobApplicationId())
                .roundNumber(request.getRoundNumber() != null ? request.getRoundNumber() : 1)
                .type(request.getType() != null ? Interview.InterviewType.valueOf(request.getType()) : Interview.InterviewType.VIDEO)
                .scheduledAt(request.getScheduledAt())
                .durationMinutes(request.getDurationMinutes() != null ? request.getDurationMinutes() : 60)
                .joinUrl(joinUrl)
                .meetingId(meetingId)
                .interviewerId(request.getInterviewerId())
                .status(Interview.InterviewStatus.SCHEDULED)
                .notes(request.getNotes())
                .createdBy(createdBy)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Interview saved = interviewRepository.save(interview);
        return toResponse(saved);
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

