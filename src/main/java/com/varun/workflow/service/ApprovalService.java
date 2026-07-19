package com.varun.workflow.service;

import com.varun.workflow.dto.request.ApprovalDecisionRequest;
import com.varun.workflow.dto.response.ApprovalResponse;
import com.varun.workflow.entity.ApprovalRequest;
import com.varun.workflow.entity.TaskStatus;
import com.varun.workflow.entity.User;
import com.varun.workflow.entity.WorkflowTask;
import com.varun.workflow.exception.ResourceNotFoundException;
import com.varun.workflow.repository.ApprovalRepository;
import com.varun.workflow.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final ApprovalRepository approvalRepository;
    private final TaskRepository taskRepository;

    public Page<ApprovalResponse> listPending(Pageable pageable) {
        return approvalRepository.findByDecision(TaskStatus.PENDING_APPROVAL, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public ApprovalResponse decide(Long approvalId, ApprovalDecisionRequest request, User reviewer) {
        ApprovalRequest approval = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new ResourceNotFoundException("No approval request with id " + approvalId));

        TaskStatus decision = request.isApproved() ? TaskStatus.APPROVED : TaskStatus.REJECTED;

        approval.setDecision(decision);
        approval.setComments(request.getComments());
        approval.setReviewedBy(reviewer);
        approval.setReviewedAt(Instant.now());
        approvalRepository.save(approval);

        WorkflowTask task = approval.getTask();
        task.setStatus(decision);
        taskRepository.save(task);

        return toResponse(approval);
    }

    private ApprovalResponse toResponse(ApprovalRequest approval) {
        return ApprovalResponse.builder()
                .id(approval.getId())
                .taskId(approval.getTask().getId())
                .taskTitle(approval.getTask().getTitle())
                .requestedByEmail(approval.getRequestedBy().getEmail())
                .reviewedByEmail(approval.getReviewedBy() != null ? approval.getReviewedBy().getEmail() : null)
                .decision(approval.getDecision())
                .comments(approval.getComments())
                .requestedAt(approval.getRequestedAt())
                .reviewedAt(approval.getReviewedAt())
                .build();
    }
}
