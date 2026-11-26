package com.sxixiy.loopforgelearn.workflow.run.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class WorkflowThreadPoolConfig {

    @Bean(
            name = "workflowNodeExecutorPool",
            destroyMethod = "shutdown"
    )
    public ExecutorService workflowNodeExecutorPool() {
        return Executors.newFixedThreadPool(4);
    }
}