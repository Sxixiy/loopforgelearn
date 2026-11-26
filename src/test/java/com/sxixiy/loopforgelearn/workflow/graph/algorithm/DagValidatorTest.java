package com.sxixiy.loopforgelearn.workflow.graph.algorithm;

import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowEdge;
import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DagValidatorTest {

    // 测试 1：正常的线性 DAG
    @Test
    void shouldSortLinearGraph() {
        var nodes = List.of(node(1), node(2), node(3));

        var edges = List.of(
                edge(1, 2),
                edge(2, 3)
        );

        var result = DagValidator.topologicalSort(nodes, edges);

        assertEquals(List.of(1L, 2L, 3L), result);
    }

    // 测试 2：多分支 DAG
    @Test
    void shouldSortDiamondGraph() {
        var nodes = List.of(
                node(1), node(2), node(3), node(4)
        );

        var edges = List.of(
                edge(1, 2),
                edge(1, 3),
                edge(2, 4),
                edge(3, 4)
        );

        var result = DagValidator.topologicalSort(nodes, edges);

        assertEquals(List.of(1L, 2L, 3L, 4L), result);
    }

    // 测试 3：孤立节点不能丢失
    @Test
    void shouldIncludeIsolatedNode() {
        var nodes = List.of(node(1), node(2), node(3));

        var edges = List.of(edge(1, 2));

        var result = DagValidator.topologicalSort(nodes, edges);

        assertEquals(3, result.size());
        assertTrue(result.contains(3L));
        assertTrue(result.indexOf(1L) < result.indexOf(2L));
    }

    // 测试 4：三个节点形成环，必须抛异常
    @Test
    void shouldRejectCycle() {
        var nodes = List.of(node(1), node(2), node(3));

        var edges = List.of(
                edge(1, 2),
                edge(2, 3),
                edge(3, 1)
        );

        assertThrows(
                IllegalStateException.class,
                () -> DagValidator.topologicalSort(nodes, edges)
        );
    }

    // 测试 5：Edge 引用了不存在的节点
    @Test
    void shouldRejectUnknownNode() {
        var nodes = List.of(node(1), node(2));

        var edges = List.of(edge(1, 999));

        assertThrows(
                IllegalArgumentException.class,
                () -> DagValidator.topologicalSort(nodes, edges)
        );
    }

    // 构造测试节点
    private WorkflowNode node(long id) {
        WorkflowNode node = new WorkflowNode();
        node.setId(id);
        return node;
    }

    // 构造测试依赖
    private WorkflowEdge edge(long source, long target) {
        WorkflowEdge edge = new WorkflowEdge();
        edge.setSourceNodeId(source);
        edge.setTargetNodeId(target);
        return edge;
    }
}