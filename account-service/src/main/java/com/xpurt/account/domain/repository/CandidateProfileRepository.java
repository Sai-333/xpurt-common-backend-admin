package com.xpurt.account.domain.repository;

import com.xpurt.account.domain.model.CandidateProfile;

import java.util.Optional;
import java.util.UUID;

public interface CandidateProfileRepository {
    Optional<CandidateProfile> findById(UUID id);
    Optional<CandidateProfile> findByAccountId(UUID accountId);
    CandidateProfile save(CandidateProfile profile);
    boolean existsByAccountId(UUID accountId);
}

