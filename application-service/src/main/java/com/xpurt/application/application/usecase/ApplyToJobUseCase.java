package com.xpurt.application.application.usecase;

import com.xpurt.application.application.dto.ApplyToJobRequest;
import com.xpurt.application.application.dto.ApplicationResponse;
import com.xpurt.application.domain.model.JobApplication;
import com.xpurt.application.domain.repository.JobApplicationRepository;
import com.xpurt.common.exception.ValidationException;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApplyToJobUseCase {
    private final JobApplicationRepository jobApplicationRepository;

    @Transactional
    public ApplicationResponse execute(UUID jobPostingId, UUID candidateProfileId, ApplyToJobRequest request) {
        // Check if already applied
        jobApplicationRepository.findByJobPostingIdAndCandidateProfileId(jobPostingId, candidateProfileId)
                .ifPresent(application -> {
                    throw new ValidationException("You have already applied to this job");
                });

        Instant now = Instant.now();

        JobApplication jobApplication = JobApplication.builder()
                .id(UuidGenerator.generate())
                .jobPostingId(jobPostingId)
                .candidateProfileId(candidateProfileId)
                .resumeUrl(request.getResumeUrl())
                .coverLetter(request.getCoverLetter())
                .status(JobApplication.ApplicationStatus.APPLIED)
                .appliedAt(now)
                .updatedAt(now)
                .build();

        JobApplication saved = jobApplicationRepository.save(jobApplication);

        return toResponse(saved);
    }

    private ApplicationResponse toResponse(JobApplication jobApplication) {
        return ApplicationResponse.builder()
                .id(jobApplication.getId())
                .jobPostingId(jobApplication.getJobPostingId())
                .candidateProfileId(jobApplication.getCandidateProfileId())
                .resumeUrl(jobApplication.getResumeUrl())
                .coverLetter(jobApplication.getCoverLetter())
                .status(jobApplication.getStatus().name())
                .overallScore(jobApplication.getOverallScore())
                .notes(jobApplication.getNotes())
                .appliedAt(jobApplication.getAppliedAt())
                .updatedAt(jobApplication.getUpdatedAt())
                .build();
    }
}

