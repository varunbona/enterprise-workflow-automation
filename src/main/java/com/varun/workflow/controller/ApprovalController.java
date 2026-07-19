package com.varun.workflow.controller;

import com.varun.workflow.dto.request.ApprovalDecisionRequest;
import com.varun.workflow.dto.response.ApprovalResponse;
import com.varun.workflow.entity.User;
import com.varun.workflow.service.ApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Access restricted to MANAGER/ADMIN roles -- see SecurityConfig's
 * authorizeHttpRequests rule for /api/approvals/**.
 */
@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @GetMapping("/pending")
    public ResponseEntity<Page<ApprovalResponse>> pending(Pageable pageable) {
        return ResponseEntity.ok(approvalService.listPending(pageable));
    }

    @PostMapping("/{id}/decision")
    public ResponseEntity<ApprovalResponse> decide(@PathVariable Long id,
                                                     @Valid @RequestBody ApprovalDecisionRequest request,
                                                     @AuthenticationPrincipal User reviewer) {
        return ResponseEntity.ok(approvalService.decide(id, request, reviewer));
    }
}
