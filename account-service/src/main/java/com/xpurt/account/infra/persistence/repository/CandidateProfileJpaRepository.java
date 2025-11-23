package com.xpurt.account.infra.persistence.repository;

import com.xpurt.account.infra.persistence.entity.CandidateProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CandidateProfileJpaRepository extends JpaRepository<CandidateProfileEntity, UUID> {
    Optional<CandidateProfileEntity> findByAccountId(UUID accountId);
    boolean existsByAccountId(UUID accountId);
}

