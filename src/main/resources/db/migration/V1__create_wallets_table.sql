CREATE TABLE wallets
(
    id             UUID PRIMARY KEY,

    customer_id    UUID           NOT NULL,

    balance_amount NUMERIC(19, 2) NOT NULL,

    currency       VARCHAR(3)     NOT NULL,

    status         VARCHAR(20)    NOT NULL,

    created_at     TIMESTAMPTZ    NOT NULL,

    updated_at     TIMESTAMPTZ    NOT NULL,

    CONSTRAINT chk_wallet_balance_non_negative CHECK (balance_amount >= 0),

    CONSTRAINT chk_wallet_currency CHECK ( currency IN ('USD', 'BOB') ),

    CONSTRAINT chk_wallet_status CHECK ( status IN ('ACTIVE', 'BLOCKED', 'CLOSED')),

    CONSTRAINT chk_wallet_timestamps CHECK ( updated_at >= created_at )
);

CREATE INDEX idx_wallets_customer_id ON wallets (customer_id);