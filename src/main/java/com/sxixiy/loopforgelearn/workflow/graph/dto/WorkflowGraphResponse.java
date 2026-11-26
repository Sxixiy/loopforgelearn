package com.sxixiy.loopforgelearn.workflow.graph.dto;

import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowEdge;

import java.util.List;

public record WorkflowGraphResponse(
        List<WorkflowNode> nodes,
        List<WorkflowEdge> edges,
        List<Long> topologicalOrder
) {}