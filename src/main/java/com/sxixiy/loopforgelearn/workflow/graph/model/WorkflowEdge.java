package com.sxixiy.loopforgelearn.workflow.graph.model;

public class WorkflowEdge {

    private Long id;
    private Long workflowId;
    private Long sourceNodeId;
    private Long targetNodeId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getWorkflowId() { return workflowId; }
    public void setWorkflowId(Long workflowId) {
        this.workflowId = workflowId;
    }

    public Long getSourceNodeId() { return sourceNodeId; }
    public void setSourceNodeId(Long sourceNodeId) {
        this.sourceNodeId = sourceNodeId;
    }

    public Long getTargetNodeId() { return targetNodeId; }
    public void setTargetNodeId(Long targetNodeId) {
        this.targetNodeId = targetNodeId;
    }
}