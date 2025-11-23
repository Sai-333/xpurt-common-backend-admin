package com.xpurt.account.infra.persistence;

import com.xpurt.account.domain.model.CandidateProfile;
import com.xpurt.account.domain.repository.CandidateProfileRepository;
import com.xpurt.account.infra.persistence.entity.CandidateProfileEntity;
import com.xpurt.account.infra.persistence.repository.CandidateProfileJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CandidateProfileRepositoryImpl implements CandidateProfileRepository {
    private final CandidateProfileJpaRepository jpaRepository;

    @Override
    public Optional<CandidateProfile> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<CandidateProfile> findByAccountId(UUID accountId) {
        return jpaRepository.findByAccountId(accountId).map(this::toDomain);
    }

    @Override
    public CandidateProfile save(CandidateProfile profile) {
        CandidateProfileEntity entity = toEntity(profile);
        CandidateProfileEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public boolean existsByAccountId(UUID accountId) {
        return jpaRepository.existsByAccountId(accountId);
    }

    private CandidateProfile toDomain(CandidateProfileEntity entity) {
        return CandidateProfile.builder()
                .id(entity.getId())
                .accountId(entity.getAccountId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .resumeUrl(entity.getResumeUrl())
                .resumeParsed(entity.getResumeParsed())
                .bio(entity.getBio())
                .location(entity.getLocation())
                .preferredLocations(entity.getPreferredLocations())
                .remotePreference(entity.getRemotePreference() != null ? 
                    CandidateProfile.RemotePreference.valueOf(entity.getRemotePreference()) : null)
                .salaryMin(entity.getSalaryMin())
                .salaryMax(entity.getSalaryMax())
                .currency(entity.getCurrency())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private CandidateProfileEntity toEntity(CandidateProfile profile) {
        return CandidateProfileEntity.builder()
                .id(profile.getId())
                .accountId(profile.getAccountId())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .resumeUrl(profile.getResumeUrl())
                .resumeParsed(profile.getResumeParsed())
                .bio(profile.getBio())
                .location(profile.getLocation())
                .preferredLocations(profile.getPreferredLocations())
                .remotePreference(profile.getRemotePreference() != null ? profile.getRemotePreference().name() : null)
                .salaryMin(profile.getSalaryMin())
                .salaryMax(profile.getSalaryMax())
                .currency(profile.getCurrency())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}

