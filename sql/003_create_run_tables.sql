CREATE TABLE workflow_runs (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               workflow_id BIGINT NOT NULL,
                               status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                               created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                               started_at DATETIME(6) NULL,
                               finished_at DATETIME(6) NULL,

                               KEY idx_run_workflow (workflow_id, id),

                               CONSTRAINT fk_run_workflow
                                   FOREIGN KEY (workflow_id)
                                       REFERENCES workflows(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE workflow_node_runs (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    run_id BIGINT NOT NULL,
                                    node_id BIGINT NOT NULL,
                                    node_key VARCHAR(64) NOT NULL,
                                    node_type VARCHAR(32) NOT NULL,
                                    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                                    started_at DATETIME(6) NULL,
                                    finished_at DATETIME(6) NULL,

                                    UNIQUE KEY uk_run_node (run_id, node_id),
                                    KEY idx_node_run_status (run_id, status),

                                    CONSTRAINT fk_node_run
                                        FOREIGN KEY (run_id)
                                            REFERENCES workflow_runs(id)
                                            ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;