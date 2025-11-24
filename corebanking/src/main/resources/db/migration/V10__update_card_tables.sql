-- Update card table
ALTER TABLE card ADD COLUMN pin VARCHAR(255);
ALTER TABLE card ADD COLUMN status VARCHAR(20) DEFAULT 'ACTIVE';
ALTER TABLE card ADD COLUMN daily_withdrawal_limit DECIMAL(18,2);
ALTER TABLE card ADD COLUMN daily_purchase_limit DECIMAL(18,2);
ALTER TABLE card ADD COLUMN contactless_enabled BOOLEAN DEFAULT TRUE;
ALTER TABLE card ADD COLUMN online_enabled BOOLEAN DEFAULT TRUE;
ALTER TABLE card ADD COLUMN updated_at DATETIME(6);
ALTER TABLE card MODIFY COLUMN card_type VARCHAR(20);

-- Create card_transaction table
CREATE TABLE card_transaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    merchant VARCHAR(255) NOT NULL,
    location VARCHAR(50),
    status VARCHAR(20) NOT NULL,
    reference VARCHAR(255) NOT NULL UNIQUE,
    transaction_date DATETIME(6),
    FOREIGN KEY (card_id) REFERENCES card(id)
);

CREATE INDEX idx_card_transaction_card_id ON card_transaction(card_id);
CREATE INDEX idx_card_transaction_date ON card_transaction(transaction_date);
