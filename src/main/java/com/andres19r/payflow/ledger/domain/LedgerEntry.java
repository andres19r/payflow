package com.andres19r.payflow.ledger.domain;

import com.andres19r.payflow.shared.domain.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class LedgerEntry {
    private final UUID id;
    private final UUID walletId;
    private final UUID transferId;
    private final LedgerEntryType type;
    private final Money amount;
    private final Instant createdAt;

    public LedgerEntry(UUID id, UUID walletId, UUID transferId, LedgerEntryType type, Money amount) {
        if (id == null || walletId == null || transferId == null || type == null) {
            throw new IllegalArgumentException("LedgerEntry parameters cannot be null");
        }
        if (amount == null || amount.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("LedgerEntry amount cannot be zero or negative");
        }
        this.id = id;
        this.walletId = walletId;
        this.transferId = transferId;
        this.type = type;
        this.amount = amount;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getWalletId() {
        return walletId;
    }

    public UUID getTransferId() {
        return transferId;
    }

    public LedgerEntryType getType() {
        return type;
    }

    public Money getAmount() {
        return amount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
