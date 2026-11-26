package com.sxixiy.loopforgelearn.workflow.run.executor;

import com.sxixiy.loopforgelearn.workflow.graph.model.WorkflowNode;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class MockNodeExecutor {

    public void execute(WorkflowNode node) {

        String threadName =
                Thread.currentThread().getName();

        System.out.printf(
                "[%s] START %s at %s%n",
                threadName,
                node.getNodeKey(),
                LocalTime.now()
        );

        switch (node.getNodeType()) {
            case "SCRIPT", "AGENT" -> simulateWork();

            default -> throw new UnsupportedOperationException(
                    "Unsupported node type: " + node.getNodeType()
            );
        }

        System.out.printf(
                "[%s] DONE  %s at %s%n",
                threadName,
                node.getNodeKey(),
                LocalTime.now()
        );
    }

    private void simulateWork() {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Execution interrupted", e
            );
        }
    }
}