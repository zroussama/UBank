-- Schema initial pour le projet Core Banking
-- 1) Customer
CREATE TABLE IF NOT EXISTS customer (
  id SERIAL PRIMARY KEY,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  email VARCHAR(200) UNIQUE NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

-- 2) Account
CREATE TABLE IF NOT EXISTS account (
  id SERIAL PRIMARY KEY,
  iban VARCHAR(34) UNIQUE NOT NULL,
  balance NUMERIC(18,2) DEFAULT 0.00 NOT NULL,
  currency CHAR(3) DEFAULT 'EUR' NOT NULL,
  customer_id INTEGER NOT NULL REFERENCES customer(id) ON DELETE CASCADE,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

-- 3) Transaction
CREATE TABLE IF NOT EXISTS transaction (
  id SERIAL PRIMARY KEY,
  account_id INTEGER REFERENCES account(id) ON DELETE CASCADE,
  amount NUMERIC(18,2) NOT NULL,
  transaction_type VARCHAR(10) NOT NULL, -- 'CREDIT' or 'DEBIT'
  reference TEXT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

-- Indexes pour performances
CREATE INDEX IF NOT EXISTS idx_account_customer ON account(customer_id);
CREATE INDEX IF NOT EXISTS idx_transaction_account ON transaction(account_id);

