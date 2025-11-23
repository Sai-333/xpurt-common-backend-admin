package com.xpurt.interview.domain.repository;

import com.xpurt.interview.domain.model.Feedback;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FeedbackRepository {
    Optional<Feedback> findById(UUID id);
    Feedback save(Feedback feedback);
    List<Feedback> findByInterviewId(UUID interviewId);
    List<Feedback> findByInterviewerId(UUID interviewerId);
}

