-- DB2 Schema for Target Table
-- target_users table (created by application)
CREATE TABLE IF NOT EXISTS target_users (
    id VARCHAR(255) PRIMARY KEY,
    account_id VARCHAR(255),
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    segment_id VARCHAR(255),
    segment_name VARCHAR(255),
    segment_code VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Note: This table is populated by the Spring Boot application
-- after consuming messages from Kafka topic "user-sync-events"

