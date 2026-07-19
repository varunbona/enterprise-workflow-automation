package com.varun.workflow.repository;

import com.varun.workflow.entity.ApprovalRequest;
import com.varun.workflow.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalRepository extends JpaRepository<ApprovalRequest, Long> {
    Page<ApprovalRequest> findByDecision(TaskStatus decision, Pageable pageable);
}
