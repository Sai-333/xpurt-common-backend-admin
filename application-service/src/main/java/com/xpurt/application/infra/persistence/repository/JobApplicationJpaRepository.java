package com.xpurt.application.infra.persistence.repository;

import com.xpurt.application.infra.persistence.entity.JobApplicationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobApplicationJpaRepository extends JpaRepository<JobApplicationEntity, UUID> {
    Page<JobApplicationEntity> findByJobPostingId(UUID jobPostingId, Pageable pageable);
    Page<JobApplicationEntity> findByCandidateProfileId(UUID candidateProfileId, Pageable pageable);
    Optional<JobApplicationEntity> findByJobPostingIdAndCandidateProfileId(UUID jobPostingId, UUID candidateProfileId);
}

