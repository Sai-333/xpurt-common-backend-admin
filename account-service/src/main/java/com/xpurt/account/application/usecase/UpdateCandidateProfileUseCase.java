package com.xpurt.account.application.usecase;

import com.xpurt.account.application.dto.CandidateProfileResponse;
import com.xpurt.account.application.dto.UpdateProfileRequest;
import com.xpurt.account.domain.model.CandidateProfile;
import com.xpurt.account.domain.repository.CandidateProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateCandidateProfileUseCase {
    private final CandidateProfileRepository profileRepository;

    @Transactional
    public CandidateProfileResponse execute(UUID profileId, UpdateProfileRequest request) {
        CandidateProfile existing = profileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        CandidateProfile updated = CandidateProfile.builder()
                .id(existing.getId())
                .accountId(existing.getAccountId())
                .firstName(request.getFirstName() != null ? request.getFirstName() : existing.getFirstName())
                .lastName(request.getLastName() != null ? request.getLastName() : existing.getLastName())
                .resumeUrl(existing.getResumeUrl())
                .resumeParsed(existing.getResumeParsed())
                .bio(request.getBio() != null ? request.getBio() : existing.getBio())
                .location(request.getLocation() != null ? request.getLocation() : existing.getLocation())
                .preferredLocations(request.getPreferredLocations() != null ? request.getPreferredLocations() : existing.getPreferredLocations())
                .remotePreference(request.getRemotePreference() != null ? 
                    CandidateProfile.RemotePreference.valueOf(request.getRemotePreference()) : existing.getRemotePreference())
                .salaryMin(request.getSalaryMin() != null ? request.getSalaryMin() : existing.getSalaryMin())
                .salaryMax(request.getSalaryMax() != null ? request.getSalaryMax() : existing.getSalaryMax())
                .currency(existing.getCurrency())
                .createdAt(existing.getCreatedAt())
                .updatedAt(Instant.now())
                .build();

        CandidateProfile saved = profileRepository.save(updated);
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

