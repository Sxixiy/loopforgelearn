package com.sxixiy.loopforgelearn.workflow.run.scheduler;

import com.sxixiy.loopforgelearn.workflow.graph.dto.WorkflowGraphResponse;
import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import com.sxixiy.loopforgelearn.workflow.run.executor.*;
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
    private final NodeExecutorRegistry registry;

    public WorkflowDagScheduler(
            @Qualifier("workflowNodeExecutorPool") ExecutorService pool,
            WorkflowRunMapper runMapper,
            NodeExecutorRegistry registry) {
        this.pool = pool;
        this.runMapper = runMapper;
        this.registry = registry;
    }

    public void execute(Long runId, WorkflowGraphResponse graph) {

        // Node ID -> Node
        Map<Long, WorkflowNode> nodeMap =
                graph.nodes().stream().collect(
                        Collectors.toMap(
                                WorkflowNode::getId,
                                Function.identity()
                        )
                );

        // 构建前置依赖表
        Map<Long, List<Long>> dependencies = new HashMap<>();

        for (WorkflowNode node : graph.nodes()) {
            dependencies.put(node.getId(), new ArrayList<>());
        }

        for (var edge : graph.edges()) {
            dependencies.get(edge.getTargetNodeId())
                    .add(edge.getSourceNodeId());
        }

        // 每个 Future 都携带节点执行结果
        Map<Long, CompletableFuture<NodeExecutionResult>> futures =
                new HashMap<>();

        for (Long nodeId : graph.topologicalOrder()) {

            List<Long> parentIds = dependencies.get(nodeId);

            // 找到所有前置节点对应的 Future
            List<CompletableFuture<NodeExecutionResult>> parentFutures =
                    new ArrayList<>();

            for (Long parentId : parentIds) {
                CompletableFuture<NodeExecutionResult> parent =
                        futures.get(parentId);

                if (parent == null) {
                    throw new IllegalStateException(
                            "Parent future not found: " + parentId
                    );
                }

                parentFutures.add(parent);
            }

            CompletableFuture<?>[] waiting =
                    parentFutures.toArray(new CompletableFuture[0]);

            // 前置节点全部成功后，收集其输出并执行当前节点
            CompletableFuture<NodeExecutionResult> future =
                    CompletableFuture.allOf(waiting)
                            .thenApplyAsync(ignored -> {

                                Map<String, String> upstreamOutputs =
                                        new LinkedHashMap<>();

                                for (int i = 0; i < parentIds.size(); i++) {
                                    Long parentId = parentIds.get(i);

                                    NodeExecutionResult parentResult =
                                            parentFutures.get(i).join();

                                    String parentKey =
                                            nodeMap.get(parentId).getNodeKey();

                                    upstreamOutputs.put(
                                            parentKey,
                                            parentResult.outputText()
                                    );
                                }

                                return executeNode(
                                        runId,
                                        nodeMap.get(nodeId),
                                        upstreamOutputs
                                );
                            }, pool);

            futures.put(nodeId, future);
        }

        // 等待所有分支完成
        CompletableFuture.allOf(
                futures.values().toArray(new CompletableFuture[0])
        ).join();
    }

    private NodeExecutionResult executeNode(
            Long runId,
            WorkflowNode node,
            Map<String, String> upstreamOutputs) {

        Long nodeId = node.getId();

        // 将上游结果整理为文本，保存到数据库
        String inputText = upstreamOutputs.entrySet().stream()
                .map(e -> "[" + e.getKey() + "]\n" + e.getValue())
                .collect(Collectors.joining("\n\n"));

        if (runMapper.tryStartNode(
                runId, nodeId, inputText) != 1) {
            throw new IllegalStateException(
                    "Cannot start node: " + nodeId
            );
        }

        try {
            // 根据节点类型找到对应的执行器
            NodeExecutor executor =
                    registry.get(node.getNodeType());

            NodeExecutionContext context =
                    new NodeExecutionContext(
                            runId,
                            node,
                            Map.copyOf(upstreamOutputs)
                    );

            // 执行任务，获取真实的返回值
            NodeExecutionResult result =
                    executor.execute(context);

            if (result == null || result.outputText() == null) {
                throw new IllegalStateException(
                        "Executor returned null output"
                );
            }

            // 保存执行结果
            if (runMapper.succeedNode(
                    runId, nodeId, result.outputText()) != 1) {
                throw new IllegalStateException(
                        "Cannot complete node: " + nodeId
                );
            }

            return result;

        } catch (RuntimeException e) {

            String error = e.getMessage() == null
                    ? e.getClass().getSimpleName()
                    : e.getMessage();

            if (error.length() > 1000) {
                error = error.substring(0, 1000);
            }

            runMapper.failNode(runId, nodeId, error);
            throw e;
        }
    }
}