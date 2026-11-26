package com.sxixiy.loopforgelearn.workflow.run.executor;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class NodeExecutorRegistry {

    private final Map<String, NodeExecutor> executors = new HashMap<>();

    public NodeExecutorRegistry(List<NodeExecutor> implementations) {
        for (NodeExecutor executor : implementations) {
            if (executors.putIfAbsent(
                    executor.type(), executor) != null) {
                throw new IllegalStateException(
                        "Duplicate executor: " + executor.type()
                );
            }
        }
    }

    public NodeExecutor get(String nodeType) {
        NodeExecutor executor = executors.get(nodeType);

        if (executor == null) {
            throw new IllegalArgumentException(
                    "Unsupported node type: " + nodeType
            );
        }

        return executor;
    }
}