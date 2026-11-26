package com.sxixiy.loopforgelearn.workflow.run.service;

import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import com.sxixiy.loopforgelearn.workflow.graph.service.WorkflowGraphService;
import com.sxixiy.loopforgelearn.workflow.run.executor.MockNodeExecutor;
import com.sxixiy.loopforgelearn.workflow.run.mapper.WorkflowRunMapper;
import com.sxixiy.loopforgelearn.workflow.run.model.WorkflowRun;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkflowRunExecutionService {

    private final WorkflowRunMapper runMapper;
    private final WorkflowRunService runService;
    private final WorkflowGraphService graphService;
    private final MockNodeExecutor executor;

    public WorkflowRunExecutionService(
            WorkflowRunMapper runMapper,
            WorkflowRunService runService,
            WorkflowGraphService graphService,
            MockNodeExecutor executor) {

        this.runMapper = runMapper;
        this.runService = runService;
        this.graphService = graphService;
        this.executor = executor;
    }

    public WorkflowRun execute(Long workflowId, Long runId) {

        // 确认 Run 存在，且属于指定工作流
        runService.getRun(workflowId, runId);

        // 防止同一个 Run 被重复启动
        if (runMapper.tryStartRun(workflowId, runId) != 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Workflow run is not PENDING"
            );
        }

        try {
            var graph = graphService.getGraph(workflowId);

            Map<Long, WorkflowNode> nodeMap =
                    graph.nodes().stream().collect(
                            Collectors.toMap(
                                    WorkflowNode::getId,
                                    Function.identity()
                            )
                    );

            // 检查 Run 的节点是否与当前工作流一致
            var runNodeIds = new HashSet<>(
                    runMapper.findNodeIds(runId)
            );

            if (!runNodeIds.equals(nodeMap.keySet())) {
                throw new IllegalStateException(
                        "Workflow nodes changed after run creation"
                );
            }

            // 根据拓扑顺序逐个执行节点
            for (Long nodeId : graph.topologicalOrder()) {

                if (runMapper.tryStartNode(runId, nodeId) != 1) {
                    throw new IllegalStateException(
                            "Cannot start node: " + nodeId
                    );
                }

                try {
                    executor.execute(nodeMap.get(nodeId));
                    if (runMapper.succeedNode(runId, nodeId) != 1) {
                        throw new IllegalStateException(
                                "Cannot complete node: " + nodeId
                        );
                    }
                } catch (RuntimeException e) {
                    runMapper.failNode(runId, nodeId);
                    throw e;
                }
            }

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