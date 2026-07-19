package com.varun.workflow.controller;

import com.varun.workflow.dto.request.TaskRequest;
import com.varun.workflow.dto.response.TaskResponse;
import com.varun.workflow.entity.TaskStatus;
import com.varun.workflow.entity.User;
import com.varun.workflow.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request,
                                                @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(request, currentUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTask(id));
    }

    @GetMapping
    public ResponseEntity<Page<TaskResponse>> list(Pageable pageable) {
        return ResponseEntity.ok(taskService.listTasks(pageable));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateStatus(@PathVariable Long id,
                                                       @RequestParam TaskStatus status,
                                                       @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(taskService.updateStatus(id, status, currentUser));
    }

    @PostMapping("/{id}/submit-for-approval")
    public ResponseEntity<TaskResponse> submitForApproval(@PathVariable Long id,
                                                            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(taskService.submitForApproval(id, currentUser));
    }
}
