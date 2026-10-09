package com.andres19r.payflow.ledger.domain;

import static org.junit.jupiter.api.Assertions.*;

import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

public class LedgerEntryTest {
    @Test
    void shouldNewLedgerEntryStoresAllAttributes() {
        UUID ledgerEntryId = UUID.randomUUID();
        UUID walletId = UUID.randomUUID();
        UUID transferId = UUID.randomUUID();
        LedgerEntry ledgerEntry =
                new LedgerEntry(ledgerEntryId, walletId, transferId, LedgerEntryType.DEBIT,
                        new Money(new BigDecimal("100.0"), Currency.BOB));
        assertNotNull(ledgerEntry.getId());
        assertEquals(ledgerEntryId, ledgerEntry.getId());
        assertNotNull(ledgerEntry.getWalletId());
        assertEquals(walletId, ledgerEntry.getWalletId());
        assertNotNull(ledgerEntry.getTransferId());
        assertEquals(transferId, ledgerEntry.getTransferId());
        assertNotNull(ledgerEntry.getType());
        assertEquals(LedgerEntryType.DEBIT, ledgerEntry.getType());
        assertNotNull(ledgerEntry.getAmount());
        assertEquals(new Money(new BigDecimal("100.0"), Currency.BOB), ledgerEntry.getAmount());
        assertNotNull(ledgerEntry.getCreatedAt());
    }

    @Test
    void shouldNotCreateLedgerEntryWithNullId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LedgerEntry(null, UUID.randomUUID(), UUID.randomUUID(), LedgerEntryType.DEBIT,
                    new Money(new BigDecimal("100.0"), Currency.BOB));
        });
    }

    @Test
    void shouldNotCreateLedgerEntryWithNullWalletId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LedgerEntry(UUID.randomUUID(), null, UUID.randomUUID(), LedgerEntryType.DEBIT,
                    new Money(new BigDecimal("100.0"), Currency.BOB));
        });
    }

    @Test
    void shouldNotCreateLedgerEntryWithNullTransferId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LedgerEntry(UUID.randomUUID(), UUID.randomUUID(), null, LedgerEntryType.DEBIT,
                    new Money(new BigDecimal("100.0"), Currency.BOB));
        });
    }

    @Test
    void shouldNotCreateLedgerEntryWithNullType() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LedgerEntry(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null,
                    new Money(new BigDecimal("100.0"), Currency.BOB));
        });
    }

    @Test
    void shouldNotCreateLedgerEntryWithNullAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LedgerEntry(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), LedgerEntryType.DEBIT, null);
        });
    }

    @Test
    void shouldNotCreateLedgerEntryWithZeroAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            new LedgerEntry(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), LedgerEntryType.DEBIT,
                    new Money(new BigDecimal("0.0"), Currency.BOB));
        });
    }
}
