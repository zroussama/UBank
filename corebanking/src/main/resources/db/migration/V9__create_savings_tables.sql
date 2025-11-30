-- V9: Create Savings & Deposit Management Tables

-- Savings Account Table
CREATE TABLE savings_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_number VARCHAR(50) NOT NULL UNIQUE,
    iban VARCHAR(34),
    balance DECIMAL(18, 2) NOT NULL DEFAULT 0.00,
    interest_rate DECIMAL(5, 2) NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    currency VARCHAR(3) NOT NULL DEFAULT 'TND',
    maturity_date DATE,
    minimum_balance DECIMAL(18, 2) DEFAULT 50.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_savings_customer_id ON savings_account(customer_id);
CREATE INDEX idx_savings_account_type ON savings_account(account_type);
CREATE INDEX idx_savings_maturity_date ON savings_account(maturity_date);
CREATE INDEX idx_savings_active ON savings_account(active);

-- Savings Transaction Table
CREATE TABLE savings_transaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    savings_account_id BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(18, 2) NOT NULL,
    balance_after DECIMAL(18, 2),
    transaction_date TIMESTAMP NOT NULL,
    reference VARCHAR(50) UNIQUE,
    notes VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (savings_account_id) REFERENCES savings_account(id)
);

CREATE INDEX idx_savings_trans_account_id ON savings_transaction(savings_account_id);
CREATE INDEX idx_savings_trans_type ON savings_transaction(transaction_type);
CREATE INDEX idx_savings_trans_date ON savings_transaction(transaction_date);

-- Interest Schedule Table
CREATE TABLE interest_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    savings_account_id BIGINT NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    interest_accrued DECIMAL(18, 2) NOT NULL,
    posted BOOLEAN NOT NULL DEFAULT FALSE,
    posted_date TIMESTAMP,
    FOREIGN KEY (savings_account_id) REFERENCES savings_account(id)
);

CREATE INDEX idx_interest_schedule_account_id ON interest_schedule(savings_account_id);
CREATE INDEX idx_interest_schedule_posted ON interest_schedule(posted);
CREATE INDEX idx_interest_schedule_period ON interest_schedule(period_start, period_end);
