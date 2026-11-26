package com.sxixiy.loopforgelearn.workflow.run.executor;

import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import java.util.Map;

public record NodeExecutionContext(
        Long runId,
        WorkflowNode node,
        Map<String, String> upstreamOutputs
) {}