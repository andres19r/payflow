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

    private static void validateCommonFields(UUID id, UUID sourceWalletId, UUID destinationWalletId, Money amount) {
        if (id == null) {
            throw new IllegalArgumentException("id cannot be null");
        }
        if (sourceWalletId == null) {
            throw new IllegalArgumentException("sourceWalletId cannot be null");
        }
        if (destinationWalletId == null) {
            throw new IllegalArgumentException("destinationWalletId cannot be null");
        }
        if (amount == null) {
            throw new IllegalArgumentException("amount cannot be null");
        }
        if (amount.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transfer amount must be greater than zero"
            );
        }
        if (sourceWalletId.equals(destinationWalletId)) {
            throw new IllegalArgumentException(
                    "Source and destination wallet IDs cannot be the same"
            );
        }
    }

    private Transfer(UUID id, UUID sourceWalletId, UUID destinationWalletId, Money amount, TransferStatus status,
                     Instant createdAt, Instant completedAt) {
        validateCommonFields(id, sourceWalletId, destinationWalletId, amount);
        this.id = id;
        this.sourceWalletId = sourceWalletId;
        this.destinationWalletId = destinationWalletId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    public Transfer(UUID id, UUID sourceWalletId, UUID destinationWalletId, Money amount) {
        this(
                id,
                sourceWalletId,
                destinationWalletId,
                amount,
                TransferStatus.PENDING,
                Instant.now(),
                null
        );
    }

    public static Transfer restore(UUID id, UUID sourceWalletId, UUID destinationWalletId, Money amount,
                                   TransferStatus status, Instant createdAt, Instant completedAt) {
        if (completedAt != null && completedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("completedAt cannot be before createdAt");
        }
        if ((status == TransferStatus.COMPLETED || status == TransferStatus.REVERSED) && completedAt == null) {
            throw new IllegalArgumentException("completedAt cannot be null for completed or reversed transfers");
        }
        if ((status == TransferStatus.PENDING || status == TransferStatus.FAILED) && completedAt != null) {
            throw new IllegalArgumentException("completedAt must be null for pending or failed transfers");
        }
        return new Transfer(id, sourceWalletId, destinationWalletId, amount, status, createdAt, completedAt);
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
