package com.sxixiy.loopforgelearn.workflow.graph.controller;

import com.sxixiy.loopforgelearn.workflow.graph.dto.CreateWorkflowEdgeRequest;
import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowEdge;
import com.sxixiy.loopforgelearn.workflow.graph.service.WorkflowGraphService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/workflows/{workflowId}/edges")
public class WorkflowEdgeController {

    private final WorkflowGraphService graphService;

    public WorkflowEdgeController(WorkflowGraphService graphService) {
        this.graphService = graphService;
    }

    @PostMapping
    public ResponseEntity<WorkflowEdge> create(
            @PathVariable("workflowId") Long workflowId,
            @Valid @RequestBody CreateWorkflowEdgeRequest request) {

        WorkflowEdge edge =
                graphService.createEdge(workflowId, request);

        return ResponseEntity
                .created(URI.create(
                        "/api/workflows/" + workflowId +
                                "/edges/" + edge.getId()
                ))
                .body(edge);
    }

    @GetMapping
    public List<WorkflowEdge> list(
            @PathVariable("workflowId") Long workflowId) {

        return graphService.listEdges(workflowId);
    }
}