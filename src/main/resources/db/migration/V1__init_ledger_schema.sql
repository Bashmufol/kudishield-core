
-- Double-entry ledger schema: accounts, journal_entries, ledger_entries, audit_logs

-- ----------------------------------------------------------------------------------------
-- accounts
-- Represents system, user, vendor, escrow, and fee wallets
-- ----------------------------------------------------------------------------------------------
CREATE TABLE accounts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_code VARCHAR(64) NOT NULL UNIQUE,
    account_type VARCHAR(20) NOT NULL,
    owner_reference VARCHAR(64),
    display_name VARCHAR(150) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'NGN',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT chk_accounts_type
                      CHECK (account_type IN ('SYSTEM', 'USER', 'VENDOR', 'ESCROW', 'FEE')),
    CONSTRAINT chk_accounts_status
                      CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED'))
);

CREATE INDEX idx_accounts_type ON accounts (account_type);
CREATE INDEX idx_accounts_owner_reference ON accounts (owner_reference);

-- -------------------------------------------------------------------------------------------------------
-- journal_entries
-- An atomic financial transaction. Every journal entry must balance across its ledger_entries rows.
-- -----------------------------------------------------------
CREATE TABLE journal_entries (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reference_code VARCHAR(64) NOT NULL UNIQUE, --idempotency / external correlation key
    description TEXT,
    transaction_timestamp TIMESTAMPTZ NOT NULL DEFAULT now(),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, POSTED, REVERSED, FAILED
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT chk_journal_entries_status
                             CHECK (status IN ('PENDING','POSTED', 'REVERSED', 'FAILED'))
);

CREATE INDEX idx_journal_entries_status ON journal_entries (status);
CREATE INDEX idx_journal_entries_timestamp ON journal_entries (transaction_timestamp);

-- -------------------------------------------------------------------------
-- ledger_entries
-- Individual debit/credit lines tied to a journal entry.
-- ---------------------------------------------------------------------------------------
CREATE TABLE ledger_entries (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    journal_entry_id BIGINT NOT NULL REFERENCES journal_entries (id),
    account_id BIGINT NOT NULL REFERENCES accounts (id),
    entry_type VARCHAR(6) NOT NULL, -- DEBIT or CREDIT
    amount NUMERIC(19,4) NOT NULL,
    currency CHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT chk_ledger_entries_type
                            CHECK (entry_type IN ('DEBIT', 'CREDIT')),
    CONSTRAINT chk_ledger_entries_amount_positive
                            CHECK (amount > 0)
);

CREATE INDEX idx_ledger_entries_journal_entry_id ON ledger_entries (journal_entry_id);
CREATE INDEX idx_ledger_entries_account_id ON ledger_entries (account_id);

-- --------------------------------------------------------------------------------
-- audit_logs
-- immutable log of schema updates and transaction execution contexts.
-- -----------------------------------------------------------------------------
CREATE TABLE audit_logs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL, -- e.g. SCHEMA, JOURNAL_ENTRY, ACCOUNT
    entity_id VARCHAR(64),
    action VARCHAR(50) NOT NULL, -- e.g. CREATE, POST, REVERSE, MIGRATE
    performed_by VARCHAR(64),
    context JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_logs_entity ON audit_logs (entity_type, entity_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs (created_at);

-- Enforce immutability: no update or delete on audit_logs.
CREATE OR REPLACE FUNCTION prevent_audit_logs_mutation()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION 'audit_logs rows are immutable: % is not permitted', TG_OP;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_audit_logs_no_update
    BEFORE UPDATE ON audit_logs
    FOR EACH ROW EXECUTE FUNCTION prevent_audit_logs_mutation();

CREATE TRIGGER trg_audit_logs_no_delete
    BEFORE DELETE ON audit_logs
    FOR EACH ROW EXECUTE FUNCTION prevent_audit_logs_mutation();

-- ---------------------------------------------------------------------------------------------
-- Double-entry balance guard.
-- Deferred constraint trigger: at commit time, verifies that every journal_entry touched in the transaction has SUM(debits) = SUM(credits).
-- -------------------------------------------------------------
CREATE OR REPLACE FUNCTION check_journal_entry_balance()
RETURNS TRIGGER AS $$
DECLARE
        v_journal_entry_id BIGINT;
        v_debit_total NUMERIC(19,4);
        v_credit_total NUMERIC(19,4);
BEGIN
    v_journal_entry_id := COALESCE(NEW.journal_entry_id, OLD.journal_entry_id);

    SELECT
        COALESCE(SUM(amount) FILTER (WHERE entry_type = 'DEBIT'), 0),
        COALESCE(SUM(amount) FILTER (WHERE entry_type = 'CREDIT'), 0)
    INTO v_debit_total, v_credit_total
    FROM ledger_entries
    WHERE journal_entry_id = v_journal_entry_id;

    IF v_debit_total <> v_credit_total THEN
       RAISE EXCEPTION
            'journal_entry_id % is unbalanced: debits=% credits=%',
            v_journal_entry_id, v_debit_total, v_credit_total;
    END IF;

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE CONSTRAINT TRIGGER trg_ledger_entries_balance_check
       AFTER INSERT OR UPDATE OR DELETE ON ledger_entries
        DEFERRABLE INITIALLY DEFERRED
        FOR EACH ROW EXECUTE FUNCTION check_journal_entry_balance();
-- -------------------------------------------------------------------------------------------------------------
-- updated_at maintenance for mutable tables.
-- ------------------------------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_accounts_set_updated_at
    BEFORE UPDATE ON accounts
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_journal_entries_set_updated_at
    BEFORE UPDATE ON journal_entries
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();




