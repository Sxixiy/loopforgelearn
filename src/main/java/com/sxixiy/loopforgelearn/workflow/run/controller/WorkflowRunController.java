package com.sxixiy.loopforgelearn.workflow.run.controller;

import com.sxixiy.loopforgelearn.workflow.run.model.WorkflowRun;
import com.sxixiy.loopforgelearn.workflow.run.service.WorkflowRunService;
import com.sxixiy.loopforgelearn.workflow.run.service.WorkflowRunExecutionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/workflows/{workflowId}/runs")
public class WorkflowRunController {

    private final WorkflowRunService runService;
    private final WorkflowRunExecutionService executionService;

    public WorkflowRunController(
            WorkflowRunService runService,
            WorkflowRunExecutionService executionService) {

        this.runService = runService;
        this.executionService = executionService;
    }

    @PostMapping
    public ResponseEntity<WorkflowRun> create(
            @PathVariable Long workflowId) {

        WorkflowRun run = runService.createRun(workflowId);

        return ResponseEntity
                .created(URI.create(
                        "/api/workflows/" + workflowId +
                                "/runs/" + run.getId()
                ))
                .body(run);
    }

    @GetMapping("/{runId}")
    public WorkflowRun get(
            @PathVariable Long workflowId,
            @PathVariable Long runId) {

        return runService.getRun(workflowId, runId);
    }

    @PostMapping("/{runId}/execute")
    public WorkflowRun execute(
            @PathVariable Long workflowId,
            @PathVariable Long runId) {

        return executionService.execute(workflowId, runId);
    }
}