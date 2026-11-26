package com.sxixiy.loopforgelearn.workflow.run.mapper;

import com.sxixiy.loopforgelearn.workflow.run.model.WorkflowRun;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface WorkflowRunMapper {

    @Insert("""
        INSERT INTO workflow_runs (workflow_id, status)
        VALUES (#{workflowId}, #{status})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(WorkflowRun run);

    @Insert("""
        INSERT INTO workflow_node_runs
            (run_id, node_id, node_key, node_type, status)
        VALUES
            (#{runId}, #{nodeId}, #{nodeKey}, #{nodeType}, 'PENDING')
        """)
    int insertNodeRun(
            @Param("runId") Long runId,
            @Param("nodeId") Long nodeId,
            @Param("nodeKey") String nodeKey,
            @Param("nodeType") String nodeType
    );

    @Select("""
        SELECT id, workflow_id, status
        FROM workflow_runs
        WHERE id = #{runId}
          AND workflow_id = #{workflowId}
        """)
    WorkflowRun findById(
            @Param("workflowId") Long workflowId,
            @Param("runId") Long runId
    );

    // 查询本次 Run 包含哪些节点
    @Select("""
    SELECT node_id
    FROM workflow_node_runs
    WHERE run_id = #{runId}
    """)
    List<Long> findNodeIds(@Param("runId") Long runId);

    // PENDING -> RUNNING
    @Update("""
    UPDATE workflow_runs
    SET status = 'RUNNING', started_at = NOW(6)
    WHERE id = #{runId}
      AND workflow_id = #{workflowId}
      AND status = 'PENDING'
    """)
    int tryStartRun(
            @Param("workflowId") Long workflowId,
            @Param("runId") Long runId
    );

    // PENDING -> RUNNING，记录输入
    @Update("""
    UPDATE workflow_node_runs
    SET status = 'RUNNING',
        started_at = NOW(6),
        input_text = #{inputText}
    WHERE run_id = #{runId}
      AND node_id = #{nodeId}
      AND status = 'PENDING'
    """)
    int tryStartNode(
            @Param("runId") Long runId,
            @Param("nodeId") Long nodeId,
            @Param("inputText") String inputText
    );

    // RUNNING -> SUCCEEDED，保存输出
    @Update("""
    UPDATE workflow_node_runs
    SET status = 'SUCCEEDED',
        finished_at = NOW(6),
        output_text = #{outputText}
    WHERE run_id = #{runId}
      AND node_id = #{nodeId}
      AND status = 'RUNNING'
    """)
    int succeedNode(
            @Param("runId") Long runId,
            @Param("nodeId") Long nodeId,
            @Param("outputText") String outputText
    );

    // RUNNING -> FAILED，保存错误
    @Update("""
    UPDATE workflow_node_runs
    SET status = 'FAILED',
        finished_at = NOW(6),
        error_message = #{errorMessage}
    WHERE run_id = #{runId}
      AND node_id = #{nodeId}
      AND status = 'RUNNING'
    """)
    int failNode(
            @Param("runId") Long runId,
            @Param("nodeId") Long nodeId,
            @Param("errorMessage") String errorMessage
    );

    // 工作流 RUNNING -> SUCCEEDED
    @Update("""
    UPDATE workflow_runs
    SET status = 'SUCCEEDED', finished_at = NOW(6)
    WHERE id = #{runId} AND status = 'RUNNING'
    """)
    int succeedRun(@Param("runId") Long runId);

    // 工作流 RUNNING -> FAILED
    @Update("""
    UPDATE workflow_runs
    SET status = 'FAILED', finished_at = NOW(6)
    WHERE id = #{runId} AND status = 'RUNNING'
    """)
    int failRun(@Param("runId") Long runId);
}