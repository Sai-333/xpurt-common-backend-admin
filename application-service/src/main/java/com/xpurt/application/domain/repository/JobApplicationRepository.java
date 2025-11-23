package com.xpurt.application.domain.repository;

import com.xpurt.application.domain.model.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface JobApplicationRepository {
    Optional<JobApplication> findById(UUID id);
    JobApplication save(JobApplication jobApplication);
    Page<JobApplication> findByJobPostingId(UUID jobPostingId, Pageable pageable);
    Page<JobApplication> findByCandidateProfileId(UUID candidateProfileId, Pageable pageable);
    Optional<JobApplication> findByJobPostingIdAndCandidateProfileId(UUID jobPostingId, UUID candidateProfileId);
}

