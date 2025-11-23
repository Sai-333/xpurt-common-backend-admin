package com.xpurt.screening.application.usecase;

import com.xpurt.screening.application.dto.AssignAssessmentRequest;
import com.xpurt.screening.domain.model.AssessmentAssignment;
import com.xpurt.screening.domain.repository.AssessmentAssignmentRepository;
import com.xpurt.screening.domain.repository.AssessmentRepository;
import com.xpurt.common.util.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssignAssessmentUseCase {
    private final AssessmentAssignmentRepository assignmentRepository;
    private final AssessmentRepository assessmentRepository;

    @Transactional
    public void execute(UUID jobApplicationId, AssignAssessmentRequest request, UUID assignedBy) {
        // Verify assessment exists
        assessmentRepository.findById(request.getAssessmentId())
                .orElseThrow(() -> new RuntimeException("Assessment not found"));

        // Check if already assigned
        if (assignmentRepository.findByAssessmentIdAndJobApplicationId(
                request.getAssessmentId(), jobApplicationId).isPresent()) {
            throw new RuntimeException("Assessment already assigned to this application");
        }

        AssessmentAssignment assignment = AssessmentAssignment.builder()
                .id(UuidGenerator.generate())
                .assessmentId(request.getAssessmentId())
                .jobApplicationId(jobApplicationId)
                .required(request.getRequired() != null ? request.getRequired() : true)
                .assignedBy(assignedBy)
                .assignedAt(Instant.now())
                .deadline(request.getDeadline())
                .build();

        assignmentRepository.save(assignment);
    }
}

