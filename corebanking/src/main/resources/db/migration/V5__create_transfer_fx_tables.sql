-- V5__create_transfer_fx_tables.sql
-- Create tables for interbank transfers and FX rates

-- Create interbank_transfer table
CREATE TABLE interbank_transfer (
    id BIGSERIAL PRIMARY KEY,
    from_iban VARCHAR(34) NOT NULL,
    to_iban VARCHAR(34) NOT NULL,
    to_bank_code VARCHAR(11),
    amount DECIMAL(18,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    fee DECIMAL(18,2) DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    transfer_type VARCHAR(20) NOT NULL DEFAULT 'INTERBANK',
    reference_number VARCHAR(50) UNIQUE,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT chk_transfer_status CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'CANCELLED')),
    CONSTRAINT chk_transfer_type CHECK (transfer_type IN ('SAME_BANK', 'INTERBANK', 'INTERNATIONAL'))
);

-- Create fx_rate table
CREATE TABLE fx_rate (
    id BIGSERIAL PRIMARY KEY,
    currency_pair VARCHAR(7) NOT NULL UNIQUE,
    rate DECIMAL(18,6) NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_interbank_from_iban ON interbank_transfer(from_iban);
CREATE INDEX idx_interbank_to_iban ON interbank_transfer(to_iban);
CREATE INDEX idx_interbank_status ON interbank_transfer(status);
CREATE INDEX idx_interbank_reference ON interbank_transfer(reference_number);
CREATE INDEX idx_fx_currency_pair ON fx_rate(currency_pair);

-- Insert default FX rates
INSERT INTO fx_rate (currency_pair, rate) VALUES
('TND/EUR', 0.30581),
('EUR/TND', 3.27000),
('TND/USD', 0.31500),
('USD/TND', 3.17460),
('EUR/USD', 1.08000),
('USD/EUR', 0.92593);
