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
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private String createdByEmail;
    private String assignedToEmail;
    private Instant createdAt;
    private Instant updatedAt;
}
