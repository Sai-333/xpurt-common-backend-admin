package com.xpurt.interview.domain.repository;

import com.xpurt.interview.domain.model.Interview;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InterviewRepository {
    Optional<Interview> findById(UUID id);
    Interview save(Interview interview);
    List<Interview> findByJobApplicationId(UUID jobApplicationId);
    List<Interview> findByInterviewerId(UUID interviewerId);
}

