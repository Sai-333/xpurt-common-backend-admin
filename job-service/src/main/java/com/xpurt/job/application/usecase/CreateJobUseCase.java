package com.xpurt.job.application.usecase;

import com.xpurt.common.util.UuidGenerator;
import com.xpurt.job.application.dto.CreateJobRequest;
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
public class CreateJobUseCase {
    private final JobPostingRepository jobPostingRepository;

    @Transactional
    public JobResponse execute(CreateJobRequest request, UUID createdBy) {
        Instant now = Instant.now();

        JobPosting jobPosting = JobPosting.builder()
                .id(UuidGenerator.generate())
                .orgId(request.getOrgId())
                .title(request.getTitle())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .responsibilities(request.getResponsibilities())
                .location(request.getLocation())
                .remoteType(request.getRemoteType() != null ? JobPosting.RemoteType.valueOf(request.getRemoteType()) : null)
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .employmentType(request.getEmploymentType() != null ? JobPosting.EmploymentType.valueOf(request.getEmploymentType()) : null)
                .status(JobPosting.JobStatus.DRAFT)
                .tags(request.getTags())
                .createdBy(createdBy)
                .createdAt(now)
                .updatedAt(now)
                .build();

        JobPosting saved = jobPostingRepository.save(jobPosting);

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

