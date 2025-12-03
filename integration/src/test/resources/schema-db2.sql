-- Schema for DB2 (H2 mock in DB2 mode)
-- This will be executed when the db2 datasource is initialized

CREATE TABLE IF NOT EXISTS offers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    target_id INT NOT NULL,
    customer_id INT NOT NULL,
    offer_id INT NOT NULL,
    offer_name VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL
);

-- Add indexes for performance
CREATE INDEX IF NOT EXISTS idx_offers_target_customer ON offers(target_id, customer_id);
CREATE INDEX IF NOT EXISTS idx_offers_status ON offers(status);
