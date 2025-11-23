-- 4) BankBranch
CREATE TABLE IF NOT EXISTS bank_branch (
  id SERIAL PRIMARY KEY,
  branch_code VARCHAR(255) UNIQUE NOT NULL,
  name VARCHAR(255) NOT NULL,
  address VARCHAR(255) NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

-- Add branch_id to account
ALTER TABLE account ADD COLUMN branch_id INTEGER;
ALTER TABLE account ADD CONSTRAINT fk_account_branch FOREIGN KEY (branch_id) REFERENCES bank_branch(id);

-- 5) Card
CREATE TABLE IF NOT EXISTS card (
  id SERIAL PRIMARY KEY,
  card_number VARCHAR(16) UNIQUE NOT NULL,
  expiry_date DATE NOT NULL,
  cvv VARCHAR(3) NOT NULL,
  type VARCHAR(10) NOT NULL, -- 'DEBIT' or 'CREDIT'
  account_id INTEGER NOT NULL REFERENCES account(id) ON DELETE CASCADE,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_account_branch ON account(branch_id);
CREATE INDEX IF NOT EXISTS idx_card_account ON card(account_id);
