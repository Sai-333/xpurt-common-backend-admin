package com.xpurt.job.infra.persistence;

import com.xpurt.job.domain.model.JobPosting;
import com.xpurt.job.domain.repository.JobPostingRepository;
import com.xpurt.job.infra.persistence.entity.JobPostingEntity;
import com.xpurt.job.infra.persistence.repository.JobPostingJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JobPostingRepositoryImpl implements JobPostingRepository {
    private final JobPostingJpaRepository jpaRepository;

    @Override
    public Optional<JobPosting> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public JobPosting save(JobPosting jobPosting) {
        JobPostingEntity entity = toEntity(jobPosting);
        JobPostingEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Page<JobPosting> findByStatus(String status, Pageable pageable) {
        return jpaRepository.findByStatus(status, pageable).map(this::toDomain);
    }

    @Override
    public Page<JobPosting> findByOrgId(UUID orgId, Pageable pageable) {
        return jpaRepository.findByOrgId(orgId, pageable).map(this::toDomain);
    }

    @Override
    public Page<JobPosting> searchPublishedJobs(String query, String location, String remoteType, String employmentType, Pageable pageable) {
        return jpaRepository.searchPublishedJobs(query, location, remoteType, employmentType, pageable).map(this::toDomain);
    }

    private JobPosting toDomain(JobPostingEntity entity) {
        return JobPosting.builder()
                .id(entity.getId())
                .orgId(entity.getOrgId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .requirements(entity.getRequirements())
                .responsibilities(entity.getResponsibilities())
                .location(entity.getLocation())
                .remoteType(entity.getRemoteType() != null ? JobPosting.RemoteType.valueOf(entity.getRemoteType()) : null)
                .salaryMin(entity.getSalaryMin())
                .salaryMax(entity.getSalaryMax())
                .currency(entity.getCurrency())
                .employmentType(entity.getEmploymentType() != null ? JobPosting.EmploymentType.valueOf(entity.getEmploymentType()) : null)
                .status(entity.getStatus() != null ? JobPosting.JobStatus.valueOf(entity.getStatus()) : JobPosting.JobStatus.DRAFT)
                .publishedAt(entity.getPublishedAt())
                .closedAt(entity.getClosedAt())
                .tags(entity.getTags())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private JobPostingEntity toEntity(JobPosting jobPosting) {
        return JobPostingEntity.builder()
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
                .closedAt(jobPosting.getClosedAt())
                .tags(jobPosting.getTags())
                .createdBy(jobPosting.getCreatedBy())
                .createdAt(jobPosting.getCreatedAt())
                .updatedAt(jobPosting.getUpdatedAt())
                .build();
    }
}

