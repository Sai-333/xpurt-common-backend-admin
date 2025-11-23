package com.xpurt.application.application.usecase;

import com.xpurt.application.application.dto.ApplicationResponse;
import com.xpurt.application.domain.model.JobApplication;
import com.xpurt.application.domain.repository.JobApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetApplicationsUseCase {
    private final JobApplicationRepository jobApplicationRepository;

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> executeForJob(UUID jobPostingId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<JobApplication> applications = jobApplicationRepository.findByJobPostingId(jobPostingId, pageable);
        return applications.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> executeForCandidate(UUID candidateProfileId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<JobApplication> applications = jobApplicationRepository.findByCandidateProfileId(candidateProfileId, pageable);
        return applications.map(this::toResponse);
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

