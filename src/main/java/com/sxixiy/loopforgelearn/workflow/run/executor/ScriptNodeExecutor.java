package com.sxixiy.loopforgelearn.workflow.run.executor;

import org.springframework.stereotype.Component;

@Component
public class ScriptNodeExecutor implements NodeExecutor {

    @Override
    public String type() {
        return "SCRIPT";
    }

    @Override
    public NodeExecutionResult execute(NodeExecutionContext context) {
        String nodeKey = context.node().getNodeKey();

        System.out.printf(
                "[%s] SCRIPT START: %s%n",
                Thread.currentThread().getName(), nodeKey
        );

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Script interrupted", e);
        }

        String output = "SCRIPT " + nodeKey
                + " completed. Upstream: "
                + context.upstreamOutputs();

        System.out.printf(
                "[%s] SCRIPT DONE: %s%n",
                Thread.currentThread().getName(), nodeKey
        );

        return new NodeExecutionResult(output);
    }
}