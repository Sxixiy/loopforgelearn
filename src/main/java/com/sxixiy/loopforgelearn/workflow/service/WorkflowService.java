package com.sxixiy.loopforgelearn.workflow.service;

import com.sxixiy.loopforgelearn.workflow.dto.CreateWorkflowRequest;
import com.sxixiy.loopforgelearn.workflow.mapper.WorkflowMapper;
import com.sxixiy.loopforgelearn.workflow.model.Workflow;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WorkflowService {

    private final WorkflowMapper workflowMapper;

    public WorkflowService(WorkflowMapper workflowMapper) {
        this.workflowMapper = workflowMapper;
    }

    public Workflow create(CreateWorkflowRequest request) {
        Workflow workflow = new Workflow();

        workflow.setName(request.name().trim());
        workflow.setDescription(
                request.description() == null
                        ? ""
                        : request.description()
        );

        workflowMapper.insert(workflow);

        return getById(workflow.getId());
    }

    public Workflow getById(Long id) {
        Workflow workflow = workflowMapper.findById(id);

        if (workflow == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Workflow not found"
            );
        }

        return workflow;
    }

    public Workflow getByIdForUpdate(Long id) {
        Workflow workflow = workflowMapper.findByIdForUpdate(id);

        if (workflow == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Workflow not found"
            );
        }

        return workflow;
    }
}
