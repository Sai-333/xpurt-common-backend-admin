package com.xpurt.job.application.usecase;

import com.xpurt.common.exception.NotFoundException;
import com.xpurt.job.application.dto.JobResponse;
import com.xpurt.job.domain.model.JobPosting;
import com.xpurt.job.domain.repository.JobPostingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetJobUseCase {
    private final JobPostingRepository jobPostingRepository;

    @Transactional(readOnly = true)
    public JobResponse execute(UUID jobId) {
        JobPosting jobPosting = jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundException("Job not found"));

        return toResponse(jobPosting);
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

