package com.sxixiy.loopforgelearn.workflow.run.executor;

import org.springframework.stereotype.Component;

@Component
public class MockAgentNodeExecutor implements NodeExecutor {

    @Override
    public String type() {
        return "AGENT";
    }

    @Override
    public NodeExecutionResult execute(NodeExecutionContext context) {
        String nodeKey = context.node().getNodeKey();

        System.out.printf(
                "[%s] AGENT START: %s%n",
                Thread.currentThread().getName(), nodeKey
        );

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Agent interrupted", e);
        }

        String output = "模拟 Agent [" + nodeKey + "] 的处理结果。\n"
                + "收到的上游数据："
                + context.upstreamOutputs();

        System.out.printf(
                "[%s] AGENT DONE: %s%n",
                Thread.currentThread().getName(), nodeKey
        );

        return new NodeExecutionResult(output);
    }
}