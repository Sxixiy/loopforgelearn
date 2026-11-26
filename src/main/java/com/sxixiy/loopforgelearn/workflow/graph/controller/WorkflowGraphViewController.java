package com.sxixiy.loopforgelearn.workflow.graph.controller;

import com.sxixiy.loopforgelearn.workflow.graph.dto.WorkflowGraphResponse;
import com.sxixiy.loopforgelearn.workflow.graph.service.WorkflowGraphService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workflows/{workflowId}/graph")
public class WorkflowGraphViewController {

    private final WorkflowGraphService graphService;

    public WorkflowGraphViewController(
            WorkflowGraphService graphService) {
        this.graphService = graphService;
    }

    @GetMapping
    public WorkflowGraphResponse getGraph(
            @PathVariable("workflowId") Long workflowId) {

        return graphService.getGraph(workflowId);
    }
}