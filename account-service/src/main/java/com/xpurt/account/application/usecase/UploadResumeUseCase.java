package com.xpurt.account.application.usecase;

import com.xpurt.account.application.dto.UploadResumeResponse;
import com.xpurt.account.domain.model.CandidateProfile;
import com.xpurt.account.domain.repository.CandidateProfileRepository;
import com.xpurt.common.infra.adapters.resume.ParsedResume;
import com.xpurt.common.infra.adapters.resume.ResumeParserService;
import com.xpurt.common.infra.adapters.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadResumeUseCase {
    private final CandidateProfileRepository profileRepository;
    private final FileStorageService fileStorageService;
    private final ResumeParserService resumeParserService;

    @Transactional
    public UploadResumeResponse execute(UUID profileId, MultipartFile file) {
        CandidateProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        try {
            // Upload file to storage
            String resumeUrl = fileStorageService.upload(
                    "resumes",
                    profileId + "/" + file.getOriginalFilename(),
                    file.getInputStream(),
                    file.getContentType(),
                    file.getSize()
            );

            // Parse resume
            ParsedResume parsed = resumeParserService.parseResume(
                    file.getInputStream(),
                    file.getOriginalFilename(),
                    file.getContentType()
            );

            // Convert ParsedResume to Map for JSONB storage
            Map<String, Object> resumeParsed = new HashMap<>();
            if (parsed.getRawData() != null) {
                resumeParsed.putAll(parsed.getRawData());
            }
            resumeParsed.put("firstName", parsed.getFirstName());
            resumeParsed.put("lastName", parsed.getLastName());
            resumeParsed.put("email", parsed.getEmail());
            resumeParsed.put("phone", parsed.getPhone());
            resumeParsed.put("location", parsed.getLocation());
            resumeParsed.put("summary", parsed.getSummary());
            resumeParsed.put("skills", parsed.getSkills());

            // Update profile with resume URL and parsed data
            CandidateProfile updated = CandidateProfile.builder()
                    .id(profile.getId())
                    .accountId(profile.getAccountId())
                    .firstName(profile.getFirstName())
                    .lastName(profile.getLastName())
                    .resumeUrl(resumeUrl)
                    .resumeParsed(resumeParsed)
                    .bio(profile.getBio())
                    .location(profile.getLocation())
                    .preferredLocations(profile.getPreferredLocations())
                    .remotePreference(profile.getRemotePreference())
                    .salaryMin(profile.getSalaryMin())
                    .salaryMax(profile.getSalaryMax())
                    .currency(profile.getCurrency())
                    .createdAt(profile.getCreatedAt())
                    .updatedAt(Instant.now())
                    .build();

            profileRepository.save(updated);

            return UploadResumeResponse.builder()
                    .resumeUrl(resumeUrl)
                    .resumeParsed(resumeParsed)
                    .build();
        } catch (IOException e) {
            log.error("Error uploading resume", e);
            throw new RuntimeException("Failed to upload resume", e);
        }
    }
}

