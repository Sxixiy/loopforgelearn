package com.sxixiy.loopforgelearn.workflow.run.scheduler;

import com.sxixiy.loopforgelearn.workflow.graph.dto.WorkflowGraphResponse;
import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import com.sxixiy.loopforgelearn.workflow.run.executor.MockNodeExecutor;
import com.sxixiy.loopforgelearn.workflow.run.mapper.WorkflowRunMapper;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class WorkflowDagScheduler {

    private final ExecutorService pool;
    private final WorkflowRunMapper runMapper;
    private final MockNodeExecutor executor;

    public WorkflowDagScheduler(
            @Qualifier("workflowNodeExecutorPool")
            ExecutorService pool,
            WorkflowRunMapper runMapper,
            MockNodeExecutor executor) {

        this.pool = pool;
        this.runMapper = runMapper;
        this.executor = executor;
    }

    public void execute(Long runId, WorkflowGraphResponse graph) {

        // 1. 建立 nodeId -> Node 映射
        Map<Long, WorkflowNode> nodeMap =
                graph.nodes().stream().collect(
                        Collectors.toMap(
                                WorkflowNode::getId,
                                Function.identity()
                        )
                );

        // 2. 建立每个节点的前置依赖表
        Map<Long, List<Long>> dependencies = new HashMap<>();

        for (WorkflowNode node : graph.nodes()) {
            dependencies.put(node.getId(), new ArrayList<>());
        }

        for (var edge : graph.edges()) {
            dependencies.get(edge.getTargetNodeId())
                    .add(edge.getSourceNodeId());
        }

        // 3. 每个节点对应一个 CompletableFuture
        Map<Long, CompletableFuture<Void>> futures =
                new HashMap<>();

        // 4. 按拓扑顺序构建任务依赖关系
        for (Long nodeId : graph.topologicalOrder()) {

            // 获取当前节点的所有前置任务
            CompletableFuture<?>[] parents =
                    dependencies.get(nodeId)
                            .stream()
                            .map(futures::get)
                            .toArray(CompletableFuture[]::new);

            // 所有前置任务成功完成，才执行当前节点
            CompletableFuture<Void> future =
                    CompletableFuture.allOf(parents)
                            .thenRunAsync(
                                    () -> executeNode(
                                            runId,
                                            nodeMap.get(nodeId)
                                    ),
                                    pool
                            );

            futures.put(nodeId, future);
        }

        // 5. 等待所有节点执行结束
        CompletableFuture.allOf(
                futures.values().toArray(
                        CompletableFuture[]::new
                )
        ).join();
    }

    private void executeNode(Long runId, WorkflowNode node) {

        Long nodeId = node.getId();

        // PENDING -> RUNNING
        if (runMapper.tryStartNode(runId, nodeId) != 1) {
            throw new IllegalStateException(
                    "Cannot start node: " + nodeId
            );
        }

        try {
            // 真正执行节点
            executor.execute(node);

            // RUNNING -> SUCCEEDED
            if (runMapper.succeedNode(runId, nodeId) != 1) {
                throw new IllegalStateException(
                        "Cannot complete node: " + nodeId
                );
            }

        } catch (RuntimeException e) {

            // RUNNING -> FAILED
            runMapper.failNode(runId, nodeId);

            throw e;
        }
    }
}