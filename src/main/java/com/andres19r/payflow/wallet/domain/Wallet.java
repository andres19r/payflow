package com.andres19r.payflow.wallet.domain;

import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.wallet.domain.exception.CurrencyMismatchException;
import com.andres19r.payflow.wallet.domain.exception.InsufficientBalanceException;
import com.andres19r.payflow.wallet.domain.exception.InvalidWalletStatusTransitionException;
import com.andres19r.payflow.wallet.domain.exception.WalletNotActiveException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class Wallet {
    private final UUID id;
    private final UUID customerId;
    private Money balance;
    private final Currency currency;
    private WalletStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    private static final Map<WalletStatus, Set<WalletStatus>> ALLOWED_STATUS_TRANSITIONS = Map.of(
            WalletStatus.ACTIVE, Set.of(WalletStatus.BLOCKED, WalletStatus.CLOSED),
            WalletStatus.BLOCKED, Set.of(WalletStatus.ACTIVE, WalletStatus.CLOSED, WalletStatus.BLOCKED),
            WalletStatus.CLOSED, Set.of()
    );

    private boolean canTransitionTo(WalletStatus newStatus) {
        return ALLOWED_STATUS_TRANSITIONS.getOrDefault(this.status, Set.of()).contains(newStatus);
    }

    private static void validateCommonFields(UUID id, UUID customerId, Money balance, Currency currency,
                                             WalletStatus status,
                                             Instant createdAt, Instant updatedAt) {
        if (id == null) throw new IllegalArgumentException("id cannot be null");
        if (customerId == null) throw new IllegalArgumentException("customerId cannot be null");
        if (balance == null) throw new IllegalArgumentException("balance cannot be null");
        if (currency == null) throw new IllegalArgumentException("currency cannot be null");
        if (status == null) throw new IllegalArgumentException("status cannot be null");
        if (createdAt == null) throw new IllegalArgumentException("createdAt cannot be null");
        if (updatedAt == null) throw new IllegalArgumentException("updatedAt cannot be null");
    }

    private Wallet(UUID id, UUID customerId, Money balance, Currency currency, WalletStatus status, Instant createdAt,
                   Instant updatedAt) {
        validateCommonFields(id, customerId, balance, currency, status, createdAt, updatedAt);
        this.id = id;
        this.customerId = customerId;
        this.balance = balance;
        this.currency = currency;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Wallet(UUID id, UUID customerId) {
        this(
                id,
                customerId,
                new Money(BigDecimal.ZERO, Currency.BOB),
                Currency.BOB,
                WalletStatus.ACTIVE,
                Instant.now(),
                Instant.now()
        );
    }

    public static Wallet restore(UUID id, UUID customerId, Money balance, Currency currency, WalletStatus status,
                                 Instant createdAt, Instant updatedAt) {
        if (balance.currency() != currency) {
            throw new IllegalArgumentException("Balance currency must match wallet currency");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("updatedAt cannot be before createdAt");
        }

        return new Wallet(id, customerId, balance, currency, status, createdAt, updatedAt);
    }


    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public Money getBalance() {
        return balance;
    }

    public Currency getCurrency() {
        return currency;
    }

    public WalletStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void validateDebit(Money amount) {
        if (this.status != WalletStatus.ACTIVE) {
            throw new WalletNotActiveException("Cannot debit a non-active wallet");
        }
        if (this.currency != amount.currency()) {
            throw new CurrencyMismatchException("Currency mismatch");
        }
        if (amount.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (this.balance.amount().compareTo(amount.amount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }
    }

    public void validateCredit(Money amount) {
        if (this.status != WalletStatus.ACTIVE) {
            throw new WalletNotActiveException("Cannot credit a non-active wallet");
        }
        if (this.currency != amount.currency()) {
            throw new CurrencyMismatchException("Currency mismatch");
        }
        if (amount.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    public void credit(Money amount) {
        this.validateCredit(amount);
        this.balance = this.balance.add(amount);
        this.updatedAt = Instant.now();
    }

    public void debit(Money amount) {
        this.validateDebit(amount);
        this.balance = this.balance.subtract(amount);
        this.updatedAt = Instant.now();
    }

    public void block() {
        if (!canTransitionTo(WalletStatus.BLOCKED)) {
            throw new InvalidWalletStatusTransitionException("Cannot block a wallet in its current state");
        }
        this.status = WalletStatus.BLOCKED;
        this.updatedAt = Instant.now();
    }

    public void activate() {
        if (!canTransitionTo(WalletStatus.ACTIVE)) {
            throw new InvalidWalletStatusTransitionException("Cannot activate a wallet in its current state");
        }
        this.status = WalletStatus.ACTIVE;
        this.updatedAt = Instant.now();
    }

    public void close() {
        if (!canTransitionTo(WalletStatus.CLOSED)) {
            throw new InvalidWalletStatusTransitionException("Cannot close a wallet in its current state");
        }
        this.status = WalletStatus.CLOSED;
        this.updatedAt = Instant.now();
    }
}
