package com.xpurt.account.application.usecase;

import com.xpurt.account.application.dto.CandidateProfileResponse;
import com.xpurt.account.application.dto.CreateProfileRequest;
import com.xpurt.account.domain.model.CandidateProfile;
import com.xpurt.account.domain.repository.CandidateProfileRepository;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateCandidateProfileUseCase {
    private final CandidateProfileRepository profileRepository;

    @Transactional
    public CandidateProfileResponse execute(UUID accountId, CreateProfileRequest request) {
        if (profileRepository.existsByAccountId(accountId)) {
            throw new RuntimeException("Profile already exists for this account");
        }

        Instant now = Instant.now();
        CandidateProfile profile = CandidateProfile.builder()
                .id(UuidGenerator.generate())
                .accountId(accountId)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .bio(request.getBio())
                .location(request.getLocation())
                .preferredLocations(request.getPreferredLocations())
                .remotePreference(request.getRemotePreference() != null ? 
                    CandidateProfile.RemotePreference.valueOf(request.getRemotePreference()) : null)
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .createdAt(now)
                .updatedAt(now)
                .build();

        CandidateProfile saved = profileRepository.save(profile);
        return toResponse(saved);
    }

    private CandidateProfileResponse toResponse(CandidateProfile profile) {
        return CandidateProfileResponse.builder()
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

