package com.xpurt.application.infra.persistence;

import com.xpurt.application.domain.model.JobApplication;
import com.xpurt.application.domain.repository.JobApplicationRepository;
import com.xpurt.application.infra.persistence.entity.JobApplicationEntity;
import com.xpurt.application.infra.persistence.repository.JobApplicationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JobApplicationRepositoryImpl implements JobApplicationRepository {
    private final JobApplicationJpaRepository jpaRepository;

    @Override
    public Optional<JobApplication> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public JobApplication save(JobApplication jobApplication) {
        JobApplicationEntity entity = toEntity(jobApplication);
        JobApplicationEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Page<JobApplication> findByJobPostingId(UUID jobPostingId, Pageable pageable) {
        return jpaRepository.findByJobPostingId(jobPostingId, pageable).map(this::toDomain);
    }

    @Override
    public Page<JobApplication> findByCandidateProfileId(UUID candidateProfileId, Pageable pageable) {
        return jpaRepository.findByCandidateProfileId(candidateProfileId, pageable).map(this::toDomain);
    }

    @Override
    public Optional<JobApplication> findByJobPostingIdAndCandidateProfileId(UUID jobPostingId, UUID candidateProfileId) {
        return jpaRepository.findByJobPostingIdAndCandidateProfileId(jobPostingId, candidateProfileId).map(this::toDomain);
    }

    private JobApplication toDomain(JobApplicationEntity entity) {
        return JobApplication.builder()
                .id(entity.getId())
                .jobPostingId(entity.getJobPostingId())
                .candidateProfileId(entity.getCandidateProfileId())
                .resumeUrl(entity.getResumeUrl())
                .coverLetter(entity.getCoverLetter())
                .status(entity.getStatus() != null ? JobApplication.ApplicationStatus.valueOf(entity.getStatus()) : JobApplication.ApplicationStatus.APPLIED)
                .overallScore(entity.getOverallScore())
                .notes(entity.getNotes())
                .appliedAt(entity.getAppliedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private JobApplicationEntity toEntity(JobApplication jobApplication) {
        return JobApplicationEntity.builder()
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

