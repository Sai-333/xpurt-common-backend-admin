package com.xpurt.job.infra.persistence.repository;

import com.xpurt.job.infra.persistence.entity.JobPostingEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JobPostingJpaRepository extends JpaRepository<JobPostingEntity, UUID> {
    Page<JobPostingEntity> findByStatus(String status, Pageable pageable);

    Page<JobPostingEntity> findByOrgId(UUID orgId, Pageable pageable);

    Page<JobPostingEntity> findByOrgIdAndStatus(UUID orgId, String status, Pageable pageable);

    @Query("SELECT j FROM JobPostingEntity j WHERE j.status = 'PUBLISHED' AND " +
           "(:query IS NULL OR :query = '' OR j.title LIKE %:query% OR j.description LIKE %:query%) AND " +
           "(:location IS NULL OR :location = '' OR j.location LIKE %:location%) AND " +
           "(:remoteType IS NULL OR :remoteType = '' OR j.remoteType = :remoteType) AND " +
           "(:employmentType IS NULL OR :employmentType = '' OR j.employmentType = :employmentType)")
    Page<JobPostingEntity> searchPublishedJobs(
            @Param("query") String query,
            @Param("location") String location,
            @Param("remoteType") String remoteType,
            @Param("employmentType") String employmentType,
            Pageable pageable
    );
}

