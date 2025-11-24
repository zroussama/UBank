-- V6__create_cheque_tables.sql
-- Create tables for cheque book requests and cheque transactions

-- Add account_type and created_at to account table if not exists
ALTER TABLE account ADD COLUMN IF NOT EXISTS account_type VARCHAR(20) DEFAULT 'CURRENT';
ALTER TABLE account ADD COLUMN IF NOT EXISTS created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;

-- Create cheque_book_request table
CREATE TABLE cheque_book_request (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    credibility_score INTEGER,
    requested_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP WITH TIME ZONE,
    processed_by VARCHAR(255),
    rejection_reason TEXT,
    FOREIGN KEY (account_id) REFERENCES account(id),
    CONSTRAINT chk_request_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);

-- Create cheque_transaction table
CREATE TABLE cheque_transaction (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL,
    cheque_number VARCHAR(50) NOT NULL UNIQUE,
    amount DECIMAL(18,2) NOT NULL,
    type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    payee_name VARCHAR(255),
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP WITH TIME ZONE,
    cleared_at TIMESTAMP WITH TIME ZONE,
    FOREIGN KEY (account_id) REFERENCES account(id),
    CONSTRAINT chk_cheque_status CHECK (status IN ('PENDING', 'CLEARED', 'BOUNCED', 'CANCELLED')),
    CONSTRAINT chk_cheque_type CHECK (type IN ('DEPOSIT', 'WITHDRAWAL'))
);

-- Create indexes
CREATE INDEX idx_cheque_request_account ON cheque_book_request(account_id);
CREATE INDEX idx_cheque_request_status ON cheque_book_request(status);
CREATE INDEX idx_cheque_transaction_account ON cheque_transaction(account_id);
CREATE INDEX idx_cheque_transaction_number ON cheque_transaction(cheque_number);
CREATE INDEX idx_cheque_transaction_status ON cheque_transaction(status);
