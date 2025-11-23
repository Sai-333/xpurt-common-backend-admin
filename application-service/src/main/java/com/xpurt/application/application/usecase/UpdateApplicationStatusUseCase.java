package com.xpurt.application.application.usecase;

import com.xpurt.application.application.dto.ApplicationResponse;
import com.xpurt.application.application.dto.UpdateApplicationStatusRequest;
import com.xpurt.application.domain.model.JobApplication;
import com.xpurt.application.domain.repository.JobApplicationRepository;
import com.xpurt.common.exception.NotFoundException;
import com.xpurt.common.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateApplicationStatusUseCase {
    private final JobApplicationRepository jobApplicationRepository;

    @Transactional
    public ApplicationResponse execute(UUID applicationId, UpdateApplicationStatusRequest request) {
        JobApplication jobApplication = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("Application not found"));

        JobApplication.ApplicationStatus newStatus;
        try {
            newStatus = JobApplication.ApplicationStatus.valueOf(request.getStatus());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid status: " + request.getStatus());
        }

        JobApplication updated = JobApplication.builder()
                .id(jobApplication.getId())
                .jobPostingId(jobApplication.getJobPostingId())
                .candidateProfileId(jobApplication.getCandidateProfileId())
                .resumeUrl(jobApplication.getResumeUrl())
                .coverLetter(jobApplication.getCoverLetter())
                .status(newStatus)
                .overallScore(jobApplication.getOverallScore())
                .notes(request.getNotes() != null ? request.getNotes() : jobApplication.getNotes())
                .appliedAt(jobApplication.getAppliedAt())
                .updatedAt(Instant.now())
                .build();

        JobApplication saved = jobApplicationRepository.save(updated);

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

