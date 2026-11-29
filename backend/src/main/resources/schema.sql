-- KL University CLOUD-09 Database Schema for MySQL
-- Automatically creates required relational tables on startup

CREATE TABLE IF NOT EXISTS events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(64) NOT NULL UNIQUE,
    correlation_id VARCHAR(64) NOT NULL UNIQUE,
    event_type VARCHAR(64) NOT NULL,
    source_system VARCHAR(64) NOT NULL,
    payload TEXT NOT NULL,
    transformed_payload TEXT,
    status VARCHAR(32) NOT NULL,
    pipeline_type VARCHAR(32) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    processing_time_ms BIGINT DEFAULT 0,
    s3_raw_uri VARCHAR(512),
    s3_processed_uri VARCHAR(512),
    retry_count INT DEFAULT 0,
    error_message TEXT,
    INDEX idx_event_id (event_id),
    INDEX idx_correlation_id (correlation_id),
    INDEX idx_status (status),
    INDEX idx_pipeline_type (pipeline_type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS event_processing_telemetry (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(64) NOT NULL,
    stage_name VARCHAR(64) NOT NULL,
    execution_time_ms BIGINT NOT NULL,
    cold_start BOOLEAN DEFAULT FALSE,
    memory_used_mb INT DEFAULT 128,
    cost_estimate_usd DOUBLE DEFAULT 0.0000002,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_telemetry_event_id (event_id),
    INDEX idx_telemetry_stage (stage_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS kpi_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    metric_name VARCHAR(64) NOT NULL,
    baseline_value DOUBLE NOT NULL,
    serverless_value DOUBLE NOT NULL,
    unit VARCHAR(32) NOT NULL,
    pass_rule VARCHAR(128) NOT NULL,
    passed BOOLEAN NOT NULL,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS negative_test_runs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_id VARCHAR(16) NOT NULL,
    title VARCHAR(128) NOT NULL,
    precondition TEXT NOT NULL,
    expected_result TEXT NOT NULL,
    observed_result TEXT NOT NULL,
    passed BOOLEAN NOT NULL,
    recovery_time_ms BIGINT NOT NULL,
    residual_risk VARCHAR(64) NOT NULL,
    logs TEXT NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_test_id (test_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
