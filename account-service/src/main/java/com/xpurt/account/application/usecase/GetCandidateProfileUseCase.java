package com.xpurt.account.application.usecase;

import com.xpurt.account.application.dto.CandidateProfileResponse;
import com.xpurt.account.domain.model.CandidateProfile;
import com.xpurt.account.domain.repository.CandidateProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetCandidateProfileUseCase {
    private final CandidateProfileRepository profileRepository;

    public CandidateProfileResponse execute(UUID profileId) {
        CandidateProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        return toResponse(profile);
    }

    public CandidateProfileResponse executeByAccountId(UUID accountId) {
        CandidateProfile profile = profileRepository.findByAccountId(accountId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        return toResponse(profile);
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

