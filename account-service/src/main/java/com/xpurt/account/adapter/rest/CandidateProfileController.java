package com.xpurt.account.adapter.rest;

import com.xpurt.account.application.dto.*;
import com.xpurt.account.application.usecase.*;
import com.xpurt.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/candidates")
@RequiredArgsConstructor
public class CandidateProfileController {

    private final GetCandidateProfileUseCase getProfileUseCase;
    private final CreateCandidateProfileUseCase createProfileUseCase;
    private final UpdateCandidateProfileUseCase updateProfileUseCase;
    private final UploadResumeUseCase uploadResumeUseCase;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> getProfile(@PathVariable("id") UUID id) {
        CandidateProfileResponse response = getProfileUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> getMyProfile() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal == null || !(principal instanceof UUID)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
        }
        UUID accountId = (UUID) principal;
        CandidateProfileResponse response = getProfileUseCase.executeByAccountId(accountId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> createProfile(
            @Valid @RequestBody CreateProfileRequest request) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal == null || !(principal instanceof UUID)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
        }
        UUID accountId = (UUID) principal;
        CandidateProfileResponse response = createProfileUseCase.execute(accountId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Profile created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> updateProfile(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateProfileRequest request) {
        CandidateProfileResponse response = updateProfileUseCase.execute(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated successfully"));
    }

    @PostMapping("/{id}/resume")
    public ResponseEntity<ApiResponse<UploadResumeResponse>> uploadResume(
            @PathVariable("id") UUID id,
            @RequestParam("file") MultipartFile file) {
        UploadResumeResponse response = uploadResumeUseCase.execute(id, file);
        return ResponseEntity.ok(ApiResponse.success(response, "Resume uploaded successfully"));
    }
}

