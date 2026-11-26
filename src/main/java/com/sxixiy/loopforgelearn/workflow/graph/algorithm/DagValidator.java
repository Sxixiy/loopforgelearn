package com.sxixiy.loopforgelearn.workflow.graph.algorithm;

import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowEdge;

import java.util.*;

public class DagValidator {

    public static List<Long> topologicalSort(
            List<WorkflowNode> nodes,
            List<WorkflowEdge> edges) {

        Map<Long, List<Long>> adjacency = new HashMap<>();
        Map<Long, Integer> inDegree = new HashMap<>();

        // 初始化每个节点的邻接表和入度
        for (WorkflowNode node : nodes) {
            adjacency.put(node.getId(), new ArrayList<>());
            inDegree.put(node.getId(), 0);
        }

        // 根据 Edge 构建有向图
        for (WorkflowEdge edge : edges) {
            Long source = edge.getSourceNodeId();
            Long target = edge.getTargetNodeId();

            if (!adjacency.containsKey(source)
                    || !inDegree.containsKey(target)) {
                throw new IllegalArgumentException(
                        "Edge references an unknown node"
                );
            }

            adjacency.get(source).add(target);
            inDegree.put(target, inDegree.get(target) + 1);
        }

        // 所有入度为 0 的节点都可以先执行
        Queue<Long> ready = new PriorityQueue<>();

        for (Map.Entry<Long, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                ready.offer(entry.getKey());
            }
        }

        List<Long> result = new ArrayList<>();

        while (!ready.isEmpty()) {
            Long current = ready.poll();
            result.add(current);

            for (Long next : adjacency.get(current)) {
                int degree = inDegree.get(next) - 1;
                inDegree.put(next, degree);

                if (degree == 0) {
                    ready.offer(next);
                }
            }
        }

        // 不能处理全部节点，说明存在循环依赖
        if (result.size() != nodes.size()) {
            throw new IllegalStateException(
                    "Workflow graph contains a cycle"
            );
        }

        return result;
    }
}