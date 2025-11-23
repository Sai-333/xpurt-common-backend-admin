package com.xpurt.job.domain.repository;

import com.xpurt.job.domain.model.JobPosting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface JobPostingRepository {
    Optional<JobPosting> findById(UUID id);
    JobPosting save(JobPosting jobPosting);
    Page<JobPosting> findByStatus(String status, Pageable pageable);
    Page<JobPosting> findByOrgId(UUID orgId, Pageable pageable);
    Page<JobPosting> searchPublishedJobs(String query, String location, String remoteType, String employmentType, Pageable pageable);
}

