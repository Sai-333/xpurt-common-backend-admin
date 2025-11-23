package com.xpurt.application.adapter.rest;

import com.xpurt.application.application.dto.ApplyToJobRequest;
import com.xpurt.application.application.dto.ApplicationResponse;
import com.xpurt.application.application.dto.UpdateApplicationStatusRequest;
import com.xpurt.application.application.usecase.ApplyToJobUseCase;
import com.xpurt.application.application.usecase.GetApplicationsUseCase;
import com.xpurt.application.application.usecase.UpdateApplicationStatusUseCase;
import com.xpurt.common.dto.ApiResponse;
import com.xpurt.common.exception.ValidationException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplyToJobUseCase applyToJobUseCase;
    private final GetApplicationsUseCase getApplicationsUseCase;
    private final UpdateApplicationStatusUseCase updateApplicationStatusUseCase;
    private final EntityManager entityManager;

    @PostMapping("/jobs/{jobId}/apply")
    public ResponseEntity<ApiResponse<ApplicationResponse>> applyToJob(
            @PathVariable("jobId") UUID jobId,
            @Valid @RequestBody(required = false) ApplyToJobRequest request) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal == null || !(principal instanceof UUID)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
        }
        UUID accountId = (UUID) principal;
        if (request == null) {
            request = new ApplyToJobRequest();
        }
        
        // Look up candidate profile ID from account ID using EntityManager
        UUID candidateProfileId;
        try {
            Query query = entityManager.createNativeQuery(
                "SELECT CAST(id AS VARCHAR) FROM candidate_profile WHERE account_id = :accountId LIMIT 1"
            );
            query.setParameter("accountId", accountId);
            Object result = query.getSingleResult();
            if (result != null) {
                candidateProfileId = UUID.fromString(result.toString());
            } else {
                throw new ValidationException("Candidate profile not found. Please create a profile first by calling POST /candidates");
            }
        } catch (jakarta.persistence.NoResultException e) {
            throw new ValidationException("Candidate profile not found. Please create a profile first by calling POST /candidates");
        } catch (Exception e) {
            throw new ValidationException("Failed to resolve candidate profile ID: " + e.getMessage());
        }
        
        ApplicationResponse response = applyToJobUseCase.execute(jobId, candidateProfileId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Application submitted successfully"));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Page<ApplicationResponse>>> getMyApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal == null || !(principal instanceof UUID)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
        }
        UUID accountId = (UUID) principal;
        
        // Look up candidate profile ID from account ID
        UUID candidateProfileId;
        try {
            Query query = entityManager.createNativeQuery(
                "SELECT id FROM candidate_profile WHERE account_id = :accountId LIMIT 1"
            );
            query.setParameter("accountId", accountId);
            Object result = query.getSingleResult();
            if (result != null) {
                candidateProfileId = (UUID) result;
            } else {
                return ResponseEntity.ok(ApiResponse.success(org.springframework.data.domain.Page.empty()));
            }
        } catch (jakarta.persistence.NoResultException e) {
            return ResponseEntity.ok(ApiResponse.success(org.springframework.data.domain.Page.empty()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to resolve candidate profile: " + e.getMessage()));
        }
        
        Page<ApplicationResponse> response = getApplicationsUseCase.executeForCandidate(candidateProfileId, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/orgs/{orgId}/jobs/{jobId}/applications")
    public ResponseEntity<ApiResponse<Page<ApplicationResponse>>> getApplicationsForJob(
            @PathVariable("orgId") UUID orgId,
            @PathVariable("jobId") UUID jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ApplicationResponse> response = getApplicationsUseCase.executeForJob(jobId, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{appId}/status")
    public ResponseEntity<ApiResponse<ApplicationResponse>> updateApplicationStatus(
            @PathVariable("appId") UUID appId,
            @Valid @RequestBody UpdateApplicationStatusRequest request) {
        ApplicationResponse response = updateApplicationStatusUseCase.execute(appId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Application status updated successfully"));
    }
}

