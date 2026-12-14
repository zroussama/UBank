-- V12: Create Investment Portfolio Management Tables (Sprint 16: Stocks, Crypto, Bonds)

CREATE TABLE investment_portfolio (
    id BIGINT IDENTITY PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES account(id)
);

CREATE INDEX idx_inv_portfolio_customer_id ON investment_portfolio(customer_id);
CREATE INDEX idx_inv_portfolio_account_id ON investment_portfolio(account_id);

CREATE TABLE investment_asset (
    id BIGINT IDENTITY PRIMARY KEY,
    portfolio_id BIGINT NOT NULL,
    symbol VARCHAR(20) NOT NULL,
    asset_name VARCHAR(100) NOT NULL,
    asset_type VARCHAR(20) NOT NULL,
    quantity DECIMAL(18, 8) NOT NULL DEFAULT 0,
    average_buy_price DECIMAL(18, 4) NOT NULL,
    current_price DECIMAL(18, 4) NOT NULL,
    coupon_rate DECIMAL(5, 2),
    maturity_date DATE,
    wallet_address VARCHAR(120),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_portfolio_symbol_type UNIQUE (portfolio_id, symbol, asset_type),
    FOREIGN KEY (portfolio_id) REFERENCES investment_portfolio(id)
);

CREATE INDEX idx_inv_asset_portfolio_id ON investment_asset(portfolio_id);
CREATE INDEX idx_inv_asset_type ON investment_asset(asset_type);

CREATE TABLE investment_order (
    id BIGINT IDENTITY PRIMARY KEY,
    portfolio_id BIGINT NOT NULL,
    symbol VARCHAR(20) NOT NULL,
    asset_type VARCHAR(20) NOT NULL,
    side VARCHAR(10) NOT NULL,
    quantity DECIMAL(18, 8) NOT NULL,
    unit_price DECIMAL(18, 4) NOT NULL,
    fee DECIMAL(18, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(18, 2) NOT NULL,
    reference VARCHAR(60) NOT NULL UNIQUE,
    executed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (portfolio_id) REFERENCES investment_portfolio(id)
);

CREATE INDEX idx_inv_order_portfolio_id ON investment_order(portfolio_id);
CREATE INDEX idx_inv_order_executed_at ON investment_order(executed_at);

ALTER TABLE transaction DROP CONSTRAINT IF EXISTS chk_transaction_category;
ALTER TABLE transaction ADD CONSTRAINT chk_transaction_category
    CHECK (category IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER', 'FEE', 'INTEREST', 'REFUND', 'INVESTMENT'));
