package com.sxixiy.loopforgelearn.workflow.run.executor;

import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import org.springframework.stereotype.Component;

@Component
public class MockNodeExecutor {

    public void execute(WorkflowNode node) {
        System.out.println("开始执行节点: " + node.getNodeKey());

        switch (node.getNodeType()) {
            case "SCRIPT", "AGENT" -> simulateWork();
            default -> throw new UnsupportedOperationException(
                    "Unsupported node type: " + node.getNodeType()
            );
        }

        System.out.println("节点执行完成: " + node.getNodeKey());
    }

    private void simulateWork() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Execution interrupted", e);
        }
    }
}