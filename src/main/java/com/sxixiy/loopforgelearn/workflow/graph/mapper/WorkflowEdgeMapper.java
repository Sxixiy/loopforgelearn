package com.sxixiy.loopforgelearn.workflow.graph.mapper;

import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowEdge;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WorkflowEdgeMapper {

    @Insert("""
        INSERT INTO workflow_edges
            (workflow_id, source_node_id, target_node_id)
        VALUES
            (#{workflowId}, #{sourceNodeId}, #{targetNodeId})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(WorkflowEdge edge);

    @Select("""
        SELECT id, workflow_id, source_node_id, target_node_id
        FROM workflow_edges
        WHERE workflow_id = #{workflowId}
        ORDER BY id
        """)
    List<WorkflowEdge> findByWorkflowId(
            @Param("workflowId") Long workflowId
    );
}