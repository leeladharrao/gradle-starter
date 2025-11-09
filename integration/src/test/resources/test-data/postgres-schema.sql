-- PostgreSQL Schema for Test Data
-- Accounts table
CREATE TABLE IF NOT EXISTS accounts (
    account_id VARCHAR(255) PRIMARY KEY,
    account_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    segment_id VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Segments table
CREATE TABLE IF NOT EXISTS segments (
    segment_id VARCHAR(255) PRIMARY KEY,
    segment_name VARCHAR(255) NOT NULL,
    segment_code VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Test data examples
INSERT INTO accounts (account_id, account_name, email, segment_id) VALUES
('TEST_001', 'Alice', 'alice@test.com', 'SEG_001'),
('TEST_002', 'Bob', 'bob@test.com', 'SEG_002'),
('TEST_003', 'Charlie', 'charlie@test.com', 'SEG_001')
ON CONFLICT (account_id) DO NOTHING;

INSERT INTO segments (segment_id, segment_name, segment_code) VALUES
('SEG_001', 'Premium', 'PREMIUM'),
('SEG_002', 'Standard', 'STANDARD'),
('SEG_003', 'Basic', 'BASIC')
ON CONFLICT (segment_id) DO NOTHING;

