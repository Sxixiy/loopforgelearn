package com.sxixiy.loopforgelearn.workflow.run.service;

import com.sxixiy.loopforgelearn.workflow.graph.service.WorkflowGraphService;
import com.sxixiy.loopforgelearn.workflow.run.mapper.WorkflowRunMapper;
import com.sxixiy.loopforgelearn.workflow.run.model.WorkflowRun;
import com.sxixiy.loopforgelearn.workflow.service.WorkflowService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WorkflowRunService {

    private final WorkflowRunMapper runMapper;
    private final WorkflowGraphService graphService;
    private final WorkflowService workflowService;

    public WorkflowRunService(
            WorkflowRunMapper runMapper,
            WorkflowGraphService graphService,
            WorkflowService workflowService) {

        this.runMapper = runMapper;
        this.graphService = graphService;
        this.workflowService = workflowService;
    }

    @Transactional
    public WorkflowRun createRun(Long workflowId) {

        // 与 Edge 创建使用相同的工作流行锁
        workflowService.getByIdForUpdate(workflowId);

        // 查询节点与依赖，同时完成 DAG 校验
        var graph = graphService.getGraph(workflowId);

        if (graph.nodes().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Workflow has no nodes"
            );
        }

        // 创建工作流执行实例
        WorkflowRun run = new WorkflowRun();
        run.setWorkflowId(workflowId);
        run.setStatus("PENDING");

        runMapper.insert(run);

        // 为每个节点初始化一次执行记录
        for (var node : graph.nodes()) {
            runMapper.insertNodeRun(
                    run.getId(),
                    node.getId(),
                    node.getNodeKey(),
                    node.getNodeType()
            );
        }

        return run;
    }

    public WorkflowRun getRun(Long workflowId, Long runId) {

        WorkflowRun run = runMapper.findById(workflowId, runId);

        if (run == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Workflow run not found"
            );
        }

        return run;
    }
}