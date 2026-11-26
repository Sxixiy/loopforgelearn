package com.sxixiy.loopforgelearn.workflow.graph.controller;

import com.sxixiy.loopforgelearn.workflow.graph.dto.CreateWorkflowNodeRequest;
import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import com.sxixiy.loopforgelearn.workflow.graph.service.WorkflowGraphService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/workflows/{workflowId}/nodes")
public class WorkflowGraphController {

    private final WorkflowGraphService graphService;

    public WorkflowGraphController(WorkflowGraphService graphService) {
        this.graphService = graphService;
    }

    @PostMapping
    public ResponseEntity<WorkflowNode> create(
            @PathVariable Long workflowId,
            @Valid @RequestBody CreateWorkflowNodeRequest request) {

        WorkflowNode node =
                graphService.createNode(workflowId, request);

        return ResponseEntity
                .created(URI.create(
                        "/api/workflows/" + workflowId
                                + "/nodes/" + node.getId()))
                .body(node);
    }

    @GetMapping
    public List<WorkflowNode> list(
            @PathVariable Long workflowId) {

        return graphService.listNodes(workflowId);
    }

    @GetMapping("/{nodeId}")
    public WorkflowNode get(
            @PathVariable Long workflowId,
            @PathVariable Long nodeId) {

        return graphService.getNode(workflowId, nodeId);
    }
}