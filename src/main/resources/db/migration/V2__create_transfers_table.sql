CREATE TABLE transfers
(
    id                    UUID PRIMARY KEY,

    source_wallet_id      UUID           NOT NULL,

    destination_wallet_id UUID           NOT NULL,

    amount                NUMERIC(19, 2) NOT NULL,

    currency              VARCHAR(3)     NOT NULL,

    status                VARCHAR(20)    NOT NULL,

    created_at            TIMESTAMPTZ    NOT NULL,

    completed_at          TIMESTAMPTZ,

    CONSTRAINT fk_transfer_source_wallet FOREIGN KEY (source_wallet_id) REFERENCES wallets (id),

    CONSTRAINT fk_transfer_destination_wallet FOREIGN KEY (destination_wallet_id) REFERENCES wallets (id),

    CONSTRAINT chk_transfer_amount_positive CHECK (amount > 0),

    CONSTRAINT chk_source_wallet_different_than_destination_wallet CHECK (source_wallet_id <> destination_wallet_id),

    CONSTRAINT chk_transfer_currency CHECK ( currency IN ('USD', 'BOB') ),

    CONSTRAINT chk_transfer_status CHECK ( status IN ('PENDING', 'COMPLETED', 'FAILED', 'REVERSED') ),

    CONSTRAINT chk_transfer_completed_at
        CHECK ( (status in ('PENDING', 'FAILED') AND completed_at IS NULL)
            OR (status in ('COMPLETED', 'REVERSED') AND completed_at IS NOT NULL) )
);

CREATE INDEX idx_transfers_source_wallet_id ON transfers (source_wallet_id);
CREATE INDEX idx_transfers_destination_wallet_id ON transfers (destination_wallet_id);
