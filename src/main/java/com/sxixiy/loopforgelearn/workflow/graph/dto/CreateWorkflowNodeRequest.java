package com.sxixiy.loopforgelearn.workflow.graph.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateWorkflowNodeRequest(

        @NotBlank
        @Size(max = 64)
        String nodeKey,

        @NotBlank
        @Size(max = 128)
        String name,

        @NotBlank
        @Pattern(regexp = "SCRIPT|AGENT|HUMAN_APPROVAL|SUB_WORKFLOW")
        String nodeType

) {
}