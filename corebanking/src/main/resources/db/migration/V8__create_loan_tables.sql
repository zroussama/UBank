-- V8: Create Loan Management Tables

-- Loan table
CREATE TABLE loan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_number VARCHAR(50) UNIQUE NOT NULL,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    loan_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    risk_level VARCHAR(20),
    principal_amount DECIMAL(18,2) NOT NULL,
    outstanding_balance DECIMAL(18,2) NOT NULL,
    interest_rate DECIMAL(5,2) NOT NULL,
    interest_type VARCHAR(30) NOT NULL,
    tenure INT NOT NULL,
    start_date DATE,
    end_date DATE,
    maturity_date DATE,
    monthly_installment DECIMAL(18,2),
    total_interest DECIMAL(18,2),
    total_amount DECIMAL(18,2),
    disbursement_date TIMESTAMP,
    last_payment_date TIMESTAMP,
    purpose VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_loan_customer ON loan(customer_id);
CREATE INDEX idx_loan_account ON loan(account_id);
CREATE INDEX idx_loan_status ON loan(status);
CREATE INDEX idx_loan_number ON loan(loan_number);

-- Loan Transaction table
CREATE TABLE loan_transaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_id BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    principal_paid DECIMAL(18,2) DEFAULT 0,
    interest_paid DECIMAL(18,2) DEFAULT 0,
    penalty_paid DECIMAL(18,2) DEFAULT 0,
    balance_after DECIMAL(18,2),
    transaction_date TIMESTAMP NOT NULL,
    reference VARCHAR(50) UNIQUE,
    notes VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_loan_transaction_loan ON loan_transaction(loan_id);
CREATE INDEX idx_loan_transaction_ref ON loan_transaction(reference);
CREATE INDEX idx_loan_transaction_date ON loan_transaction(transaction_date);

-- Loan Schedule table
CREATE TABLE loan_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_id BIGINT NOT NULL,
    installment_number INT NOT NULL,
    due_date DATE NOT NULL,
    principal_due DECIMAL(18,2) NOT NULL,
    interest_due DECIMAL(18,2) NOT NULL,
    total_due DECIMAL(18,2) NOT NULL,
    principal_paid DECIMAL(18,2) DEFAULT 0,
    interest_paid DECIMAL(18,2) DEFAULT 0,
    total_paid DECIMAL(18,2) DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    paid_date TIMESTAMP,
    penalty_amount DECIMAL(18,2) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_loan_schedule_loan ON loan_schedule(loan_id);
CREATE INDEX idx_loan_schedule_status ON loan_schedule(status);
CREATE INDEX idx_loan_schedule_due_date ON loan_schedule(due_date);

-- Loan Application table
CREATE TABLE loan_application (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_number VARCHAR(50) UNIQUE NOT NULL,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    loan_type VARCHAR(20) NOT NULL,
    requested_amount DECIMAL(18,2) NOT NULL,
    tenure INT NOT NULL,
    purpose VARCHAR(500),
    monthly_income DECIMAL(18,2),
    employment_type VARCHAR(50),
    employer_name VARCHAR(255),
    credit_score INT,
    risk_level VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    application_date TIMESTAMP NOT NULL,
    processed_date TIMESTAMP,
    processed_by BIGINT,
    approval_notes TEXT,
    rejection_reason TEXT,
    loan_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_loan_app_customer ON loan_application(customer_id);
CREATE INDEX idx_loan_app_status ON loan_application(status);
CREATE INDEX idx_loan_app_number ON loan_application(application_number);

-- Customer Credit Profile table
CREATE TABLE customer_credit_profile (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT UNIQUE NOT NULL,
    credit_score INT NOT NULL DEFAULT 0,
    total_loans INT NOT NULL DEFAULT 0,
    active_loans INT NOT NULL DEFAULT 0,
    defaulted_loans INT NOT NULL DEFAULT 0,
    total_borrowed DECIMAL(18,2) DEFAULT 0,
    total_repaid DECIMAL(18,2) DEFAULT 0,
    current_debt DECIMAL(18,2) DEFAULT 0,
    risk_level VARCHAR(20) DEFAULT 'MEDIUM',
    risk_flags TEXT,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_credit_profile_customer ON customer_credit_profile(customer_id);
CREATE INDEX idx_credit_profile_score ON customer_credit_profile(credit_score);
