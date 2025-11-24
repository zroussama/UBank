-- V7__update_cheque_transaction.sql
-- Update cheque_transaction table for SOAP processing

-- Add new columns for SOAP cheque processing
ALTER TABLE cheque_transaction ADD COLUMN IF NOT EXISTS issuer_iban VARCHAR(34) NOT NULL DEFAULT '';
ALTER TABLE cheque_transaction ADD COLUMN IF NOT EXISTS beneficiary_iban VARCHAR(34) NOT NULL DEFAULT '';
ALTER TABLE cheque_transaction ADD COLUMN IF NOT EXISTS processing_reference VARCHAR(50) UNIQUE;
ALTER TABLE cheque_transaction ADD COLUMN IF NOT EXISTS reason TEXT;
ALTER TABLE cheque_transaction ADD COLUMN IF NOT EXISTS transaction_date TIMESTAMP WITH TIME ZONE;
ALTER TABLE cheque_transaction ADD COLUMN IF NOT EXISTS expected_clearing_date TIMESTAMP WITH TIME ZONE;

-- Update cheque status constraint to include ACCEPTED and REJECTED
ALTER TABLE cheque_transaction DROP CONSTRAINT IF EXISTS chk_cheque_status;
ALTER TABLE cheque_transaction ADD CONSTRAINT chk_cheque_status 
    CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'CLEARED', 'BOUNCED', 'CANCELLED'));

-- Create index on processing reference
CREATE INDEX IF NOT EXISTS idx_cheque_processing_ref ON cheque_transaction(processing_reference);

-- Create index on issuer and beneficiary IBANs
CREATE INDEX IF NOT EXISTS idx_cheque_issuer_iban ON cheque_transaction(issuer_iban);
CREATE INDEX IF NOT EXISTS idx_cheque_beneficiary_iban ON cheque_transaction(beneficiary_iban);
