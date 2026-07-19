package com.varun.workflow.repository;

import com.varun.workflow.entity.TaskStatus;
import com.varun.workflow.entity.WorkflowTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<WorkflowTask, Long> {
    Page<WorkflowTask> findByStatus(TaskStatus status, Pageable pageable);
    Page<WorkflowTask> findByAssignedToId(Long userId, Pageable pageable);
    Page<WorkflowTask> findByCreatedById(Long userId, Pageable pageable);
}
