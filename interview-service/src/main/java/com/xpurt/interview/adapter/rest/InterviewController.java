package com.xpurt.interview.adapter.rest;

import com.xpurt.interview.application.dto.*;
import com.xpurt.interview.application.usecase.*;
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
@RequestMapping("/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final ScheduleInterviewUseCase scheduleInterviewUseCase;
    private final GetInterviewUseCase getInterviewUseCase;
    private final SubmitFeedbackUseCase submitFeedbackUseCase;

    @PostMapping("/applications/{appId}")
    public ResponseEntity<ApiResponse<InterviewResponse>> scheduleInterview(
            @PathVariable("appId") UUID appId,
            @Valid @RequestBody ScheduleInterviewRequest request) {
        request.setJobApplicationId(appId);
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal == null || !(principal instanceof UUID)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
        }
        UUID createdBy = (UUID) principal;
        InterviewResponse response = scheduleInterviewUseCase.execute(request, createdBy);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Interview scheduled successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InterviewResponse>> getInterview(@PathVariable("id") UUID id) {
        InterviewResponse response = getInterviewUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/applications/{appId}")
    public ResponseEntity<ApiResponse<List<InterviewResponse>>> getInterviewsByApplication(@PathVariable("appId") UUID appId) {
        List<InterviewResponse> response = getInterviewUseCase.executeByApplicationId(appId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<InterviewResponse>>> getMyInterviews() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal == null || !(principal instanceof UUID)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
        }
        UUID accountId = (UUID) principal;
        // For candidates: find interviews by their applications
        // For interviewers: find interviews where they are assigned as interviewer
        List<InterviewResponse> response = getInterviewUseCase.executeByAccountId(accountId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/feedback")
    public ResponseEntity<ApiResponse<FeedbackResponse>> submitFeedback(
            @PathVariable("id") UUID id,
            @Valid @RequestBody SubmitFeedbackRequest request) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal == null || !(principal instanceof UUID)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
        }
        UUID interviewerId = (UUID) principal;
        request.setInterviewerId(interviewerId);
        FeedbackResponse response = submitFeedbackUseCase.execute(id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Feedback submitted successfully"));
    }
}

