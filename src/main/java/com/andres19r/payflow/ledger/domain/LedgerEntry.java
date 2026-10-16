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
        this(
                id,
                walletId,
                transferId,
                type,
                amount,
                Instant.now()
        );
    }

    private LedgerEntry(UUID id, UUID walletId, UUID transferId, LedgerEntryType type, Money amount,
                        Instant createdAt) {
        if (id == null) throw new IllegalArgumentException("id cannot be null");
        if (walletId == null) throw new IllegalArgumentException("walletId cannot be null");
        if (transferId == null) throw new IllegalArgumentException("transferId cannot be null");
        if (type == null) throw new IllegalArgumentException("type cannot be null");
        if (amount == null || amount.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        if (createdAt == null) throw new IllegalArgumentException("createdAt cannot be null");
        this.id = id;
        this.walletId = walletId;
        this.transferId = transferId;
        this.type = type;
        this.amount = amount;
        this.createdAt = createdAt;
    }

    public static LedgerEntry restore(UUID id, UUID walletId, UUID transferId, LedgerEntryType type, Money amount,
                                      Instant createdAt) {
        return new LedgerEntry(id, walletId, transferId, type, amount, createdAt);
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
