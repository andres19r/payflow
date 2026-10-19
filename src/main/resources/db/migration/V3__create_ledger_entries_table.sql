CREATE TABLE ledger_entries
(
    id          UUID PRIMARY KEY,

    wallet_id   UUID           NOT NULL,

    transfer_id UUID           NOT NULL,

    type        VARCHAR(20)    NOT NULL,

    amount      NUMERIC(19, 2) NOT NULL,

    currency    VARCHAR(3)     NOT NULL,

    created_at  TIMESTAMPTZ    NOT NULL,

    CONSTRAINT fk_ledger_entry_wallet FOREIGN KEY (wallet_id) REFERENCES wallets (id),

    CONSTRAINT fk_ledger_entry_transfer FOREIGN KEY (transfer_id) REFERENCES transfers (id),

    CONSTRAINT chk_ledger_entry_type CHECK ( type IN ('DEBIT', 'CREDIT') ),

    CONSTRAINT chk_ledger_entry_amount_positive CHECK (amount > 0),

    CONSTRAINT chk_ledger_entry_currency CHECK ( currency IN ('USD', 'BOB') )
);

CREATE INDEX idx_ledger_entries_wallet_id ON ledger_entries (wallet_id);

CREATE INDEX idx_ledger_entries_transfer_id ON ledger_entries (transfer_id);