package com.sxixiy.loopforgelearn.workflow.run.executor;

public interface NodeExecutor {

    // 当前执行器支持的节点类型
    String type();

    // 执行节点，并返回结果
    NodeExecutionResult execute(NodeExecutionContext context);
}