package com.xpurt.job.application.usecase;

import com.xpurt.job.application.dto.JobResponse;
import com.xpurt.job.application.dto.JobSearchRequest;
import com.xpurt.job.domain.model.JobPosting;
import com.xpurt.job.domain.repository.JobPostingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SearchJobsUseCase {
    private final JobPostingRepository jobPostingRepository;

    @Transactional(readOnly = true)
    public Page<JobResponse> execute(JobSearchRequest request) {
        Pageable pageable = PageRequest.of(
                request.getPage() != null ? request.getPage() : 0,
                request.getSize() != null ? request.getSize() : 20
        );

        Page<JobPosting> jobs = jobPostingRepository.searchPublishedJobs(
                request.getQuery(),
                request.getLocation(),
                request.getRemoteType(),
                request.getEmploymentType(),
                pageable
        );

        return jobs.map(this::toResponse);
    }

    private JobResponse toResponse(JobPosting jobPosting) {
        return JobResponse.builder()
                .id(jobPosting.getId())
                .orgId(jobPosting.getOrgId())
                .title(jobPosting.getTitle())
                .description(jobPosting.getDescription())
                .requirements(jobPosting.getRequirements())
                .responsibilities(jobPosting.getResponsibilities())
                .location(jobPosting.getLocation())
                .remoteType(jobPosting.getRemoteType() != null ? jobPosting.getRemoteType().name() : null)
                .salaryMin(jobPosting.getSalaryMin())
                .salaryMax(jobPosting.getSalaryMax())
                .currency(jobPosting.getCurrency())
                .employmentType(jobPosting.getEmploymentType() != null ? jobPosting.getEmploymentType().name() : null)
                .status(jobPosting.getStatus().name())
                .publishedAt(jobPosting.getPublishedAt())
                .tags(jobPosting.getTags())
                .createdAt(jobPosting.getCreatedAt())
                .updatedAt(jobPosting.getUpdatedAt())
                .build();
    }
}

