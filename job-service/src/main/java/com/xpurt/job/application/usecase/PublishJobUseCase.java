package com.xpurt.job.application.usecase;

import com.xpurt.common.exception.NotFoundException;
import com.xpurt.common.exception.ValidationException;
import com.xpurt.job.application.dto.JobResponse;
import com.xpurt.job.domain.model.JobPosting;
import com.xpurt.job.domain.repository.JobPostingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PublishJobUseCase {
    private final JobPostingRepository jobPostingRepository;

    @Transactional
    public JobResponse execute(UUID jobId) {
        JobPosting jobPosting = jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundException("Job not found"));

        if (jobPosting.getStatus() == JobPosting.JobStatus.PUBLISHED) {
            throw new ValidationException("Job is already published");
        }

        if (jobPosting.getStatus() == JobPosting.JobStatus.CLOSED || 
            jobPosting.getStatus() == JobPosting.JobStatus.ARCHIVED) {
            throw new ValidationException("Cannot publish a closed or archived job");
        }

        JobPosting updated = JobPosting.builder()
                .id(jobPosting.getId())
                .orgId(jobPosting.getOrgId())
                .title(jobPosting.getTitle())
                .description(jobPosting.getDescription())
                .requirements(jobPosting.getRequirements())
                .responsibilities(jobPosting.getResponsibilities())
                .location(jobPosting.getLocation())
                .remoteType(jobPosting.getRemoteType())
                .salaryMin(jobPosting.getSalaryMin())
                .salaryMax(jobPosting.getSalaryMax())
                .currency(jobPosting.getCurrency())
                .employmentType(jobPosting.getEmploymentType())
                .status(JobPosting.JobStatus.PUBLISHED)
                .publishedAt(Instant.now())
                .closedAt(jobPosting.getClosedAt())
                .tags(jobPosting.getTags())
                .createdBy(jobPosting.getCreatedBy())
                .createdAt(jobPosting.getCreatedAt())
                .updatedAt(Instant.now())
                .build();

        JobPosting saved = jobPostingRepository.save(updated);

        return toResponse(saved);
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

