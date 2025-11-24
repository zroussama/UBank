-- V4__add_business_rules.sql
-- Add business rule columns to accounts and transactions

-- Add status column to account table
ALTER TABLE account ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';
ALTER TABLE account ADD CONSTRAINT chk_account_status CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED'));

-- Add limit columns to account table
ALTER TABLE account ADD COLUMN daily_limit DECIMAL(18,2) DEFAULT 50000.00;
ALTER TABLE account ADD COLUMN minimum_balance DECIMAL(18,2) DEFAULT 100.00;

-- Add category column to transaction table
ALTER TABLE transaction ADD COLUMN category VARCHAR(20) NOT NULL DEFAULT 'TRANSFER';
ALTER TABLE transaction ADD CONSTRAINT chk_transaction_category 
    CHECK (category IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER', 'FEE', 'INTEREST', 'REFUND'));

-- Create index for account status queries
CREATE INDEX idx_account_status ON account(status);

-- Create index for transaction category queries
CREATE INDEX idx_transaction_category ON transaction(category);

-- Update existing accounts to ACTIVE status (already default)
UPDATE account SET status = 'ACTIVE' WHERE status IS NULL;

-- Update existing transactions with appropriate categories
UPDATE transaction SET category = 
    CASE 
        WHEN type = 'DEPOSIT' THEN 'DEPOSIT'
        WHEN type = 'WITHDRAWAL' THEN 'WITHDRAWAL'
        WHEN type = 'TRANSFER' THEN 'TRANSFER'
        ELSE 'TRANSFER'
    END
WHERE category IS NULL OR category = 'TRANSFER';
