package com.sxixiy.loopforgelearn.workflow.controller;

import com.sxixiy.loopforgelearn.workflow.dto.CreateWorkflowRequest;
import com.sxixiy.loopforgelearn.workflow.model.Workflow;
import com.sxixiy.loopforgelearn.workflow.service.WorkflowService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping
    public ResponseEntity<Workflow> create(
            @Valid @RequestBody CreateWorkflowRequest request) {

        Workflow workflow = workflowService.create(request);

        return ResponseEntity
                .created(URI.create("/api/workflows/" + workflow.getId()))
                .body(workflow);
    }

    @GetMapping("/{id}")
    public Workflow getById(@PathVariable("id") Long id) {
        return workflowService.getById(id);
    }
}
