-- Schema for Postgres (H2 mock)
-- This will be executed when the postgres datasource is initialized

CREATE TABLE IF NOT EXISTS segments (
    segment_id INT PRIMARY KEY,
    segment_name VARCHAR(255) NOT NULL,
    target_id INT NOT NULL,
    customer_id INT NOT NULL
);

CREATE TABLE IF NOT EXISTS offer_segment_mapping (
    id INT AUTO_INCREMENT PRIMARY KEY,
    segment_id INT NOT NULL,
    offer_id INT NOT NULL,
    offer_name VARCHAR(255) NOT NULL,
    FOREIGN KEY (segment_id) REFERENCES segments(segment_id)
);

-- Add indexes for performance
CREATE INDEX IF NOT EXISTS idx_segments_target_customer ON segments(target_id, customer_id);
CREATE INDEX IF NOT EXISTS idx_offer_mapping_segment ON offer_segment_mapping(segment_id);
