package com.varun.workflow.dto.response;

import com.varun.workflow.entity.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalResponse {
    private Long id;
    private Long taskId;
    private String taskTitle;
    private String requestedByEmail;
    private String reviewedByEmail;
    private TaskStatus decision;
    private String comments;
    private Instant requestedAt;
    private Instant reviewedAt;
}
