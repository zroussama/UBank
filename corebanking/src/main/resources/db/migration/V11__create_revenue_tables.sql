CREATE TABLE revenue_entry (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    account_id BIGINT,
    transaction_id BIGINT,
    date_recorded DATE NOT NULL,
    country VARCHAR(50),
    created_at DATETIME(6)
);

CREATE INDEX idx_revenue_account_id ON revenue_entry(account_id);
CREATE INDEX idx_revenue_date_recorded ON revenue_entry(date_recorded);
CREATE INDEX idx_revenue_country ON revenue_entry(country);
