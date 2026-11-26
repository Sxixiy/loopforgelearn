
-- 工作流节点表
CREATE TABLE IF NOT EXISTS workflow_nodes (
                                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                              workflow_id BIGINT NOT NULL,
                                              node_key VARCHAR(64) NOT NULL,
    name VARCHAR(128) NOT NULL,
    node_type VARCHAR(32) NOT NULL,
    config JSON NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    UNIQUE KEY uk_workflow_node_key (workflow_id, node_key),
    UNIQUE KEY uk_workflow_node_identity (workflow_id, id),

    CONSTRAINT fk_node_workflow
    FOREIGN KEY (workflow_id)
    REFERENCES workflows(id)
    ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 工作流节点依赖关系表
CREATE TABLE IF NOT EXISTS workflow_edges (
                                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                              workflow_id BIGINT NOT NULL,
                                              source_node_id BIGINT NOT NULL,
                                              target_node_id BIGINT NOT NULL,
                                              created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    UNIQUE KEY uk_workflow_edge
(workflow_id, source_node_id, target_node_id),

    KEY idx_edge_target (workflow_id, target_node_id),

    CONSTRAINT chk_no_self_edge
    CHECK (source_node_id <> target_node_id),

    CONSTRAINT fk_edge_source
    FOREIGN KEY (workflow_id, source_node_id)
    REFERENCES workflow_nodes(workflow_id, id)
    ON DELETE CASCADE,

    CONSTRAINT fk_edge_target
    FOREIGN KEY (workflow_id, target_node_id)
    REFERENCES workflow_nodes(workflow_id, id)
    ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
