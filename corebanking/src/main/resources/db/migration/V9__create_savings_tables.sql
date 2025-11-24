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
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_customer_id (customer_id),
    INDEX idx_account_type (account_type),
    INDEX idx_maturity_date (maturity_date),
    INDEX idx_active (active)
);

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
    INDEX idx_savings_account_id (savings_account_id),
    INDEX idx_transaction_type (transaction_type),
    INDEX idx_transaction_date (transaction_date),
    FOREIGN KEY (savings_account_id) REFERENCES savings_account(id)
);

-- Interest Schedule Table
CREATE TABLE interest_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    savings_account_id BIGINT NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    interest_accrued DECIMAL(18, 2) NOT NULL,
    posted BOOLEAN NOT NULL DEFAULT FALSE,
    posted_date TIMESTAMP,
    INDEX idx_savings_account_id (savings_account_id),
    INDEX idx_posted (posted),
    INDEX idx_period (period_start, period_end),
    FOREIGN KEY (savings_account_id) REFERENCES savings_account(id)
);
