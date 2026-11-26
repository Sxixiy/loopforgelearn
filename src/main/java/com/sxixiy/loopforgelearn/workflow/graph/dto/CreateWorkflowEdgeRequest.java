package com.sxixiy.loopforgelearn.workflow.graph.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateWorkflowEdgeRequest(

        @NotNull
        @Positive
        Long sourceNodeId,

        @NotNull
        @Positive
        Long targetNodeId

) {}