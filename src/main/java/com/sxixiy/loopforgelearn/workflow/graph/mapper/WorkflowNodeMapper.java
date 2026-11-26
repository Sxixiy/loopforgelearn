package com.sxixiy.loopforgelearn.workflow.graph.mapper;

import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WorkflowNodeMapper {

    @Insert("""
            INSERT INTO workflow_nodes
                (workflow_id, node_key, name, node_type)
            VALUES
                (#{workflowId}, #{nodeKey}, #{name}, #{nodeType})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(WorkflowNode node);

    @Select("""
            SELECT id, workflow_id, node_key, name, node_type
            FROM workflow_nodes
            WHERE workflow_id = #{workflowId}
            ORDER BY id
            """)
    List<WorkflowNode> findByWorkflowId(
            @Param("workflowId") Long workflowId
    );

    @Select("""
            SELECT id, workflow_id, node_key, name, node_type
            FROM workflow_nodes
            WHERE workflow_id = #{workflowId}
              AND id = #{nodeId}
            """)
    WorkflowNode findById(
            @Param("workflowId") Long workflowId,
            @Param("nodeId") Long nodeId
    );
}