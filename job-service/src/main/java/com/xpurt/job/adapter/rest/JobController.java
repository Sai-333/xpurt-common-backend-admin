package com.xpurt.job.adapter.rest;

import com.xpurt.common.dto.ApiResponse;
import com.xpurt.job.application.dto.CreateJobRequest;
import com.xpurt.job.application.dto.JobResponse;
import com.xpurt.job.application.dto.JobSearchRequest;
import com.xpurt.job.application.usecase.CreateJobUseCase;
import com.xpurt.job.application.usecase.GetJobUseCase;
import com.xpurt.job.application.usecase.PublishJobUseCase;
import com.xpurt.job.application.usecase.SearchJobsUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final CreateJobUseCase createJobUseCase;
    private final SearchJobsUseCase searchJobsUseCase;
    private final GetJobUseCase getJobUseCase;
    private final PublishJobUseCase publishJobUseCase;

    @PostMapping("/orgs/{orgId}/jobs")
    public ResponseEntity<ApiResponse<JobResponse>> createJob(
            @PathVariable("orgId") UUID orgId,
            @Valid @RequestBody CreateJobRequest request) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal == null || !(principal instanceof UUID)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication required"));
        }
        UUID accountId = (UUID) principal;
        request.setOrgId(orgId);
        JobResponse response = createJobUseCase.execute(request, accountId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Job created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<JobResponse>>> searchJobs(
            @Valid @ModelAttribute JobSearchRequest request) {
        Page<JobResponse> response = searchJobsUseCase.execute(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<ApiResponse<JobResponse>> getJob(@PathVariable("jobId") UUID jobId) {
        JobResponse response = getJobUseCase.execute(jobId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/orgs/{orgId}/jobs/{jobId}/publish")
    public ResponseEntity<ApiResponse<JobResponse>> publishJob(
            @PathVariable("orgId") UUID orgId,
            @PathVariable("jobId") UUID jobId) {
        JobResponse response = publishJobUseCase.execute(jobId);
        return ResponseEntity.ok(ApiResponse.success(response, "Job published successfully"));
    }
}

