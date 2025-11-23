package com.xpurt.interview.infra.persistence.repository;

import com.xpurt.interview.infra.persistence.entity.InterviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InterviewJpaRepository extends JpaRepository<InterviewEntity, UUID> {
    List<InterviewEntity> findByJobApplicationId(UUID jobApplicationId);
    List<InterviewEntity> findByInterviewerId(UUID interviewerId);
}

