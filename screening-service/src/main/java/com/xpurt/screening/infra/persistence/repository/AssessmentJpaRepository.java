package com.xpurt.screening.infra.persistence.repository;

import com.xpurt.screening.infra.persistence.entity.AssessmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AssessmentJpaRepository extends JpaRepository<AssessmentEntity, UUID> {
    List<AssessmentEntity> findByOrgId(UUID orgId);
}

