-- Schema for DB2 (H2 mock in DB2 mode)
-- This will be executed when the db2 datasource is initialized

CREATE TABLE IF NOT EXISTS OFFER_ITEM (
    id INT AUTO_INCREMENT PRIMARY KEY,
    target_id INT NOT NULL,
    customer_id INT NOT NULL,
    offer_id INT NOT NULL,
    offer_name VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    start_date DATE,
    end_date DATE,
    created_ts TIMESTAMP,
    updated_ts TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS OFFER_VALUES (
    id INT AUTO_INCREMENT PRIMARY KEY,
    offer_id INT NOT NULL,
    val_key VARCHAR(100) NOT NULL,
    val_value VARCHAR(255),
    created_ts TIMESTAMP,
    updated_ts TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS OFFER_TARGET (
    id INT AUTO_INCREMENT PRIMARY KEY,
    offer_id INT NOT NULL,
    target_id INT NOT NULL,
    is_eligible BOOLEAN DEFAULT FALSE,
    created_ts TIMESTAMP,
    updated_ts TIMESTAMP
);

CREATE TABLE IF NOT EXISTS EVENT_STORE (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(100),
    event_type VARCHAR(100),
    payload CLOB,
    processed_ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add indexes for performance
CREATE INDEX IF NOT EXISTS idx_offer_item_target_customer ON OFFER_ITEM(target_id, customer_id);
CREATE INDEX IF NOT EXISTS idx_offer_item_status ON OFFER_ITEM(status);
CREATE INDEX IF NOT EXISTS idx_offer_values_offer_id ON OFFER_VALUES(offer_id);
CREATE INDEX IF NOT EXISTS idx_event_store_event_id ON EVENT_STORE(event_id);
