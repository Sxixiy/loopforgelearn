package com.sxixiy.loopforgelearn.workflow.graph.service;

import com.sxixiy.loopforgelearn.workflow.graph.dto.CreateWorkflowNodeRequest;
import com.sxixiy.loopforgelearn.workflow.graph.mapper.WorkflowNodeMapper;
import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import com.sxixiy.loopforgelearn.workflow.model.Workflow;
import com.sxixiy.loopforgelearn.workflow.service.WorkflowService;
import com.sxixiy.loopforgelearn.workflow.graph.dto.CreateWorkflowEdgeRequest;
import com.sxixiy.loopforgelearn.workflow.graph.mapper.WorkflowEdgeMapper;
import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowEdge;
import com.sxixiy.loopforgelearn.workflow.graph.algorithm.DagValidator;
import com.sxixiy.loopforgelearn.workflow.graph.dto.WorkflowGraphResponse;
import com.sxixiy.loopforgelearn.workflow.graph.algorithm.DagValidator;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.ArrayList;

@Service
public class WorkflowGraphService {

    private final WorkflowNodeMapper nodeMapper;
    private final WorkflowService workflowService;
    private final WorkflowEdgeMapper edgeMapper;

    public WorkflowGraphService(
            WorkflowNodeMapper nodeMapper,
            WorkflowEdgeMapper edgeMapper,
            WorkflowService workflowService) {

        this.nodeMapper = nodeMapper;
        this.edgeMapper = edgeMapper;
        this.workflowService = workflowService;
    }

    public WorkflowNode createNode(
            Long workflowId,
            CreateWorkflowNodeRequest request) {

        Workflow workflow = workflowService.getById(workflowId);

        if (!"DRAFT".equals(workflow.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft workflows can be edited"
            );
        }

        WorkflowNode node = new WorkflowNode();
        node.setWorkflowId(workflowId);
        node.setNodeKey(request.nodeKey().trim());
        node.setName(request.name().trim());
        node.setNodeType(request.nodeType());

        try {
            nodeMapper.insert(node);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Node key already exists in this workflow"
            );
        }

        return getNode(workflowId, node.getId());
    }

    public WorkflowNode getNode(Long workflowId, Long nodeId) {
        WorkflowNode node =
                nodeMapper.findById(workflowId, nodeId);

        if (node == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Workflow node not found"
            );
        }

        return node;
    }

    public List<WorkflowNode> listNodes(Long workflowId) {
        workflowService.getById(workflowId);

        return nodeMapper.findByWorkflowId(workflowId);
    }

    @Transactional
    public WorkflowEdge createEdge(
            Long workflowId,
            CreateWorkflowEdgeRequest request) {

        var workflow = workflowService.getByIdForUpdate(workflowId);
        var nodes = nodeMapper.findByWorkflowId(workflowId);

        var edges = new ArrayList<>(
                edgeMapper.findByWorkflowId(workflowId)
        );

        if (!"DRAFT".equals(workflow.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft workflows can be edited"
            );
        }

        Long sourceId = request.sourceNodeId();
        Long targetId = request.targetNodeId();

        // 不允许节点依赖自己
        if (sourceId.equals(targetId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Source and target cannot be the same node"
            );
        }

        // 确保两个节点都属于这个工作流
        if (nodeMapper.findById(workflowId, sourceId) == null ||
                nodeMapper.findById(workflowId, targetId) == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Source or target node not found in this workflow"
            );
        }

        WorkflowEdge edge = new WorkflowEdge();
        edge.setWorkflowId(workflowId);
        edge.setSourceNodeId(sourceId);
        edge.setTargetNodeId(targetId);

        // 将即将创建的 Edge 临时加入图中
        edges.add(edge);

        // 插入数据库之前验证 DAG
        try {
            DagValidator.topologicalSort(nodes, edges);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Adding this edge would create a cycle",
                    e
            );
        }

        // DAG 合法
        try {
            edgeMapper.insert(edge);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Edge already exists"
            );
        }

        return edge;
    }

    public List<WorkflowEdge> listEdges(Long workflowId) {
        workflowService.getById(workflowId);
        return edgeMapper.findByWorkflowId(workflowId);
    }

    public WorkflowGraphResponse getGraph(Long workflowId) {

        workflowService.getById(workflowId);

        var nodes = nodeMapper.findByWorkflowId(workflowId);
        var edges = edgeMapper.findByWorkflowId(workflowId);

        List<Long> order;

        try {
            order = DagValidator.topologicalSort(nodes, edges);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Workflow graph contains a cycle",
                    e
            );
        }

        return new WorkflowGraphResponse(nodes, edges, order);
    }
}

