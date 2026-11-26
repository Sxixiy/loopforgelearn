package com.sxixiy.loopforgelearn.workflow.run.service;

import com.sxixiy.loopforgelearn.workflow.graph.service.WorkflowGraphService;
import com.sxixiy.loopforgelearn.workflow.run.mapper.WorkflowRunMapper;
import com.sxixiy.loopforgelearn.workflow.run.model.WorkflowRun;
import com.sxixiy.loopforgelearn.workflow.run.scheduler.WorkflowDagScheduler;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;

@Service
public class WorkflowRunExecutionService {

    private final WorkflowRunMapper runMapper;
    private final WorkflowRunService runService;
    private final WorkflowGraphService graphService;
    private final WorkflowDagScheduler scheduler;

    public WorkflowRunExecutionService(
            WorkflowRunMapper runMapper,
            WorkflowRunService runService,
            WorkflowGraphService graphService,
            WorkflowDagScheduler scheduler) {

        this.runMapper = runMapper;
        this.runService = runService;
        this.graphService = graphService;
        this.scheduler = scheduler;
    }

    public WorkflowRun execute(Long workflowId, Long runId) {

        // 检查 Run 是否存在
        runService.getRun(workflowId, runId);

        // 防止重复执行
        if (runMapper.tryStartRun(workflowId, runId) != 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Workflow run is not PENDING"
            );
        }

        try {
            // 获取当前 DAG
            var graph = graphService.getGraph(workflowId);

            // 确认节点集合没有变化
            var runNodeIds = new HashSet<>(
                    runMapper.findNodeIds(runId)
            );

            var graphNodeIds = new HashSet<Long>();

            for (var node : graph.nodes()) {
                graphNodeIds.add(node.getId());
            }

            if (!runNodeIds.equals(graphNodeIds)) {
                throw new IllegalStateException(
                        "Workflow nodes changed after run creation"
                );
            }

            // 核心：DAG 并行调度
            scheduler.execute(runId, graph);

            // 所有任务完成，工作流成功
            if (runMapper.succeedRun(runId) != 1) {
                throw new IllegalStateException(
                        "Cannot complete workflow run"
                );
            }

            return runService.getRun(workflowId, runId);

        } catch (RuntimeException e) {

            runMapper.failRun(runId);

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Workflow execution failed",
                    e
            );
        }
    }
}