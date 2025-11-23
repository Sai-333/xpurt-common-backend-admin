package com.xpurt.screening.adapter.rest;

import com.xpurt.screening.application.dto.*;
import com.xpurt.screening.application.usecase.*;
import com.xpurt.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/assessments")
@RequiredArgsConstructor
public class AssessmentController {

    private final CreateAssessmentUseCase createAssessmentUseCase;
    private final GetAssessmentsUseCase getAssessmentsUseCase;
    private final AssignAssessmentUseCase assignAssessmentUseCase;
    private final StartAssessmentAttemptUseCase startAttemptUseCase;
    private final SubmitAssessmentAttemptUseCase submitAttemptUseCase;

    @PostMapping
    public ResponseEntity<ApiResponse<AssessmentResponse>> createAssessment(
            @Valid @RequestBody CreateAssessmentRequest request) {
        UUID createdBy = (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        AssessmentResponse response = createAssessmentUseCase.execute(request, createdBy);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Assessment created successfully"));
    }

    @GetMapping("/orgs/{orgId}")
    public ResponseEntity<ApiResponse<List<AssessmentResponse>>> getAssessments(@PathVariable("orgId") UUID orgId) {
        List<AssessmentResponse> response = getAssessmentsUseCase.execute(orgId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/applications/{appId}/assign")
    public ResponseEntity<ApiResponse<Void>> assignAssessment(
            @PathVariable("appId") UUID appId,
            @Valid @RequestBody AssignAssessmentRequest request) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal == null || !(principal instanceof UUID)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
        }
        UUID assignedBy = (UUID) principal;
        assignAssessmentUseCase.execute(appId, request, assignedBy);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(null, "Assessment assigned successfully"));
    }

    @PostMapping("/{assessmentId}/attempts/start")
    public ResponseEntity<ApiResponse<AssessmentAttemptResponse>> startAttempt(
            @PathVariable("assessmentId") UUID assessmentId,
            @RequestParam("jobApplicationId") UUID jobApplicationId) {
        AssessmentAttemptResponse response = startAttemptUseCase.execute(assessmentId, jobApplicationId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Assessment attempt started"));
    }

    @PostMapping("/{assessmentId}/attempts/{attemptId}/submit")
    public ResponseEntity<ApiResponse<AssessmentAttemptResponse>> submitAttempt(
            @PathVariable("assessmentId") UUID assessmentId,
            @PathVariable("attemptId") UUID attemptId,
            @Valid @RequestBody SubmitAttemptRequest request) {
        AssessmentAttemptResponse response = submitAttemptUseCase.execute(attemptId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Assessment submitted successfully"));
    }
}

