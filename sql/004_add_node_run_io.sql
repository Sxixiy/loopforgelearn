ALTER TABLE workflow_node_runs
    ADD COLUMN input_text LONGTEXT NULL,
    ADD COLUMN output_text LONGTEXT NULL,
    ADD COLUMN error_message TEXT NULL;