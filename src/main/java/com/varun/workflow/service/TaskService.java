package com.varun.workflow.service;

import com.varun.workflow.dto.request.TaskRequest;
import com.varun.workflow.dto.response.TaskResponse;
import com.varun.workflow.entity.ApprovalRequest;
import com.varun.workflow.entity.TaskStatus;
import com.varun.workflow.entity.User;
import com.varun.workflow.entity.WorkflowTask;
import com.varun.workflow.exception.AccessDeniedExceptionCompat;
import com.varun.workflow.exception.ResourceNotFoundException;
import com.varun.workflow.repository.ApprovalRepository;
import com.varun.workflow.repository.TaskRepository;
import com.varun.workflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ApprovalRepository approvalRepository;

    @Transactional
    public TaskResponse createTask(TaskRequest request, User creator) {
        User assignedTo = null;
        if (request.getAssignedToId() != null) {
            assignedTo = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No user with id " + request.getAssignedToId()));
        }

        WorkflowTask task = WorkflowTask.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(TaskStatus.OPEN)
                .createdBy(creator)
                .assignedTo(assignedTo)
                .build();

        return toResponse(taskRepository.save(task));
    }

    public TaskResponse getTask(Long id) {
        return toResponse(findTaskOrThrow(id));
    }

    public Page<TaskResponse> listTasks(Pageable pageable) {
        return taskRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatus newStatus, User actor) {
        WorkflowTask task = findTaskOrThrow(id);
        task.setStatus(newStatus);
        return toResponse(taskRepository.save(task));
    }

    /**
     * Submits a task for manager/admin approval. This is the entry point into
     * the approval-routing flow described in the workflow design.
     */
    @Transactional
    public TaskResponse submitForApproval(Long taskId, User requester) {
        WorkflowTask task = findTaskOrThrow(taskId);

        boolean isCreator = task.getCreatedBy().getId().equals(requester.getId());
        boolean isAssignee = task.getAssignedTo() != null
                && task.getAssignedTo().getId().equals(requester.getId());

        if (!isCreator && !isAssignee) {
            throw new AccessDeniedExceptionCompat("Only the task creator or assignee can submit it for approval");
        }

        task.setStatus(TaskStatus.PENDING_APPROVAL);
        taskRepository.save(task);


        ApprovalRequest approval = ApprovalRequest.builder()
                .task(task)
                .requestedBy(requester)
                .decision(TaskStatus.PENDING_APPROVAL)
                .build();
        approvalRepository.save(approval);

        return toResponse(task);
    }

    private WorkflowTask findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No task with id " + id));
    }

    private TaskResponse toResponse(WorkflowTask task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .createdByEmail(task.getCreatedBy() != null ? task.getCreatedBy().getEmail() : null)
                .assignedToEmail(task.getAssignedTo() != null ? task.getAssignedTo().getEmail() : null)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
