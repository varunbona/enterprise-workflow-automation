package com.varun.workflow.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApprovalDecisionRequest {

    @NotNull
    private boolean approved;

    private String comments;
}
