package com.andres19r.payflow.transfer.domain;

import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.domain.exception.InvalidTransferStatusTransitionException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class Transfer {
    private final UUID id;
    private final UUID sourceWalletId;
    private final UUID destinationWalletId;
    private final Money amount;
    private TransferStatus status;
    private final Instant createdAt;
    private Instant completedAt;

    private static final Map<TransferStatus, Set<TransferStatus>> ALLOWED_STATUS_TRANSITIONS = Map.of(
            TransferStatus.PENDING, Set.of(TransferStatus.COMPLETED, TransferStatus.FAILED),
            TransferStatus.COMPLETED, Set.of(TransferStatus.REVERSED),
            TransferStatus.FAILED, Set.of(),
            TransferStatus.REVERSED, Set.of()
    );

    private boolean canTransitionTo(TransferStatus newStatus) {
        return ALLOWED_STATUS_TRANSITIONS.getOrDefault(this.status, Set.of()).contains(newStatus);
    }

    public Transfer(UUID id, UUID sourceWalletId, UUID destinationWalletId, Money amount) {
        if (id == null || sourceWalletId == null || destinationWalletId == null || amount == null) {
            throw new IllegalArgumentException("Transfer parameters cannot be null");
        }
        if (amount.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }
        if (sourceWalletId.equals(destinationWalletId)) {
            throw new IllegalArgumentException("Source and destination wallet IDs cannot be the same");
        }
        this.id = id;
        this.sourceWalletId = sourceWalletId;
        this.destinationWalletId = destinationWalletId;
        this.amount = amount;
        this.status = TransferStatus.PENDING;
        this.createdAt = Instant.now();
        this.completedAt = null;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSourceWalletId() {
        return sourceWalletId;
    }

    public UUID getDestinationWalletId() {
        return destinationWalletId;
    }

    public Money getAmount() {
        return amount;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void complete() {
        if (!canTransitionTo(TransferStatus.COMPLETED)) {
            throw new InvalidTransferStatusTransitionException(
                    "Cannot transition from " + this.status + " to COMPLETED");
        }
        this.status = TransferStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    public void fail() {
        if (!canTransitionTo(TransferStatus.FAILED)) {
            throw new InvalidTransferStatusTransitionException(
                    "Cannot transition from " + this.status + " to FAILED");
        }
        this.status = TransferStatus.FAILED;
    }

    public void reverse() {
        if (!canTransitionTo(TransferStatus.REVERSED)) {
            throw new InvalidTransferStatusTransitionException(
                    "Cannot transition from " + this.status + " to REVERSED");
        }
        this.status = TransferStatus.REVERSED;
    }
}
