package com.andres19r.payflow.wallet.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.wallet.domain.exception.CurrencyMismatchException;
import com.andres19r.payflow.wallet.domain.exception.InsufficientBalanceException;
import com.andres19r.payflow.wallet.domain.exception.InvalidWalletStatusTransitionException;
import com.andres19r.payflow.wallet.domain.exception.WalletNotActiveException;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class WalletTest {

    @Test
    void shouldCreateWalletWithZeroBalance() {
        Wallet newWallet = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        assertEquals(new BigDecimal("0.00"), newWallet.getBalance().amount());
    }

    @Test
    void shouldCreateWalletAsActive() {
        Wallet wallet = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        assertEquals(WalletStatus.ACTIVE, wallet.getStatus());
    }

    @Test
    void shouldIncreaseBalanceWhenCredited() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.credit(new Money(new BigDecimal("100.00"), Currency.BOB));
        assertEquals(new BigDecimal("100.00"), w1.getBalance().amount());
    }

    @Test
    void shouldDecreaseBalanceWhenDebited() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.credit(new Money(new BigDecimal("100.00"), Currency.BOB));
        w1.debit(new Money(new BigDecimal("50.00"), Currency.BOB));
        assertEquals(new BigDecimal("50.00"), w1.getBalance().amount());
    }

    @Test
    void shouldNotDebitMoreThanBalance() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.credit(new Money(new BigDecimal("100.00"), Currency.BOB));
        assertThrows(InsufficientBalanceException.class, () -> {
            w1.debit(new Money(new BigDecimal("150.00"), Currency.BOB));
        });
    }

    @Test
    void shouldNotCreditDifferentCurrencies() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        assertThrows(CurrencyMismatchException.class, () -> {
            w1.credit(new Money(new BigDecimal("100.00"), Currency.USD));
        });
    }

    @Test
    void shouldNotDebitDifferentCurrencies() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        assertThrows(CurrencyMismatchException.class, () -> {
            w1.debit(new Money(new BigDecimal("100.00"), Currency.USD));
        });
    }

    @Test
    void shouldNotDebitIfWalletIsBlocked() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.block();
        assertThrows(WalletNotActiveException.class, () -> {
            w1.debit(new Money(new BigDecimal("100.00"), Currency.BOB));
        });
    }

    @Test
    void shouldNotCreditIfWalletIsBlocked() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.block();
        assertThrows(WalletNotActiveException.class, () -> {
            w1.credit(new Money(new BigDecimal("100.00"), Currency.BOB));
        });
    }

    @Test
    void shouldBeAbleToActivateABlockedWallet() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.block();
        w1.activate();
        assertEquals(WalletStatus.ACTIVE, w1.getStatus());
    }

    @Test
    void shouldNotDebitIfWalletIsClosed() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.close();
        assertThrows(WalletNotActiveException.class, () -> {
            w1.debit(new Money(new BigDecimal("100.00"), Currency.BOB));
        });
    }

    @Test
    void shouldNotCreditIfWalletIsClosed() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.close();
        assertThrows(WalletNotActiveException.class, () -> {
            w1.credit(new Money(new BigDecimal("100.00"), Currency.BOB));
        });
    }

    @Test
    void shouldNotActivateAClosedWallet() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.close();
        assertThrows(InvalidWalletStatusTransitionException.class, w1::activate);
    }

    @Test
    void shouldCloseABlockedWallet() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.block();
        assertEquals(WalletStatus.BLOCKED, w1.getStatus());
        w1.close();
        assertEquals(WalletStatus.CLOSED, w1.getStatus());
    }

    @Test
    void shouldBeAbleToBlockAnActiveWallet() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.block();
        assertEquals(WalletStatus.BLOCKED, w1.getStatus());
    }

    @Test
    void shouldBeAbleToCloseAnActiveWallet() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.close();
        assertEquals(WalletStatus.CLOSED, w1.getStatus());
    }

    @Test
    void shouldNotBlockAClosedWallet() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.close();
        assertThrows(InvalidWalletStatusTransitionException.class, w1::block);
        assertEquals(WalletStatus.CLOSED, w1.getStatus());
    }

    @Test
    void shouldBeAbleToBlockABlockedWallet() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        w1.block();
        assertEquals(WalletStatus.BLOCKED, w1.getStatus());
        w1.block();
        assertEquals(WalletStatus.BLOCKED, w1.getStatus());
    }

    @Test
    void shouldNotCreditAnInvalidAmount() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        assertThrows(IllegalArgumentException.class, () -> {
            w1.credit(new Money(new BigDecimal("-100.00"), Currency.BOB));
        });
    }

    @Test
    void shouldNotDebitAnInvalidAmount() {
        Wallet w1 = new Wallet(UUID.randomUUID(), UUID.randomUUID());
        assertThrows(IllegalArgumentException.class, () -> {
            w1.debit(new Money(new BigDecimal("-100.00"), Currency.BOB));
        });
    }

    @Test
    void shouldKeepBalanceWhenRestored() {
        Money balance = new Money(new BigDecimal("100.00"), Currency.BOB);
        Wallet wallet = Wallet.restore(
                UUID.randomUUID(),
                UUID.randomUUID(),
                balance,
                Currency.BOB,
                WalletStatus.ACTIVE,
                Instant.now(),
                Instant.now()
        );
        assertEquals(balance, wallet.getBalance());
    }

    @Test
    void shouldKeepStatusWhenRestored() {
        Wallet wallet = Wallet.restore(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB),
                Currency.BOB,
                WalletStatus.BLOCKED,
                Instant.now(),
                Instant.now()
        );
        assertEquals(WalletStatus.BLOCKED, wallet.getStatus());
    }

    @Test
    void shouldKeepCreatedAtWhenRestored() {
        Instant createdAt = Instant.now();
        Wallet wallet = Wallet.restore(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB),
                Currency.BOB,
                WalletStatus.BLOCKED,
                createdAt,
                Instant.now()
        );
        assertEquals(createdAt, wallet.getCreatedAt());
    }

    @Test
    void shouldKeepUpdatedAtWhenRestored() {
        Instant updatedAt = Instant.now().plusSeconds(60);
        Wallet wallet = Wallet.restore(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB),
                Currency.BOB,
                WalletStatus.BLOCKED,
                Instant.now(),
                updatedAt
        );
        assertEquals(updatedAt, wallet.getUpdatedAt());
    }

    @Test
    void shouldRejectUpdatedAtBeforeCreatedAtWhenRestored() {
        Instant createdAt = Instant.now();
        Instant updatedAt = createdAt.minusSeconds(60);
        assertThrows(IllegalArgumentException.class, () -> {
            Wallet.restore(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    new Money(new BigDecimal("100.00"), Currency.BOB),
                    Currency.BOB,
                    WalletStatus.BLOCKED,
                    createdAt,
                    updatedAt
            );
        });
    }

    @Test
    void shouldRejectNullValuesWhenRestored() {
        assertThrows(IllegalArgumentException.class, () -> {
            Wallet.restore(
                    null,
                    UUID.randomUUID(),
                    new Money(new BigDecimal("100.00"), Currency.BOB),
                    Currency.BOB,
                    WalletStatus.BLOCKED,
                    Instant.now(),
                    Instant.now()
            );
        });
        assertThrows(IllegalArgumentException.class, () -> {
            Wallet.restore(
                    UUID.randomUUID(),
                    null,
                    new Money(new BigDecimal("100.00"), Currency.BOB),
                    Currency.BOB,
                    WalletStatus.BLOCKED,
                    Instant.now(),
                    Instant.now()
            );
        });
        assertThrows(IllegalArgumentException.class, () -> {
            Wallet.restore(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    null,
                    Currency.BOB,
                    WalletStatus.BLOCKED,
                    Instant.now(),
                    Instant.now()
            );
        });
        assertThrows(IllegalArgumentException.class, () -> {
            Wallet.restore(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    new Money(new BigDecimal("100.00"), Currency.BOB),
                    null,
                    WalletStatus.BLOCKED,
                    Instant.now(),
                    Instant.now()
            );
        });
        assertThrows(IllegalArgumentException.class, () -> {
            Wallet.restore(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    new Money(new BigDecimal("100.00"), Currency.BOB),
                    Currency.BOB,
                    null,
                    Instant.now(),
                    Instant.now()
            );
        });
        assertThrows(IllegalArgumentException.class, () -> {
            Wallet.restore(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    new Money(new BigDecimal("100.00"), Currency.BOB),
                    Currency.BOB,
                    WalletStatus.BLOCKED,
                    null,
                    Instant.now()
            );
        });
        assertThrows(IllegalArgumentException.class, () -> {
            Wallet.restore(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    new Money(new BigDecimal("100.00"), Currency.BOB),
                    Currency.BOB,
                    WalletStatus.BLOCKED,
                    Instant.now(),
                    null
            );
        });
    }

    @Test
    void shouldRejectMismatchedBalanceCurrencyWhenRestored() {
        assertThrows(IllegalArgumentException.class, () -> {
            Wallet.restore(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    new Money(new BigDecimal("100.00"), Currency.USD),
                    Currency.BOB,
                    WalletStatus.BLOCKED,
                    Instant.now(),
                    Instant.now()
            );
        });
    }
}
