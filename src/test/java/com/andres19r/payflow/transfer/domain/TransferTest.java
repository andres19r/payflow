package com.andres19r.payflow.transfer.domain;

import static org.junit.jupiter.api.Assertions.*;

import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.domain.exception.InvalidTransferStatusTransitionException;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

public class TransferTest {
    @Test
    void shouldNewTransferStartsPending() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        assertEquals(TransferStatus.PENDING, transfer.getStatus());
    }

    @Test
    void shouldNewTransferHaveCreatedAt() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        assertNotNull(transfer.getCreatedAt());
    }

    @Test
    void shouldNewTransferHaveNullCompletedAt() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        assertNull(transfer.getCompletedAt());
    }

    @Test
    void shouldNotCreateTransferWithNullId() {
        assertThrows(IllegalArgumentException.class, () -> new Transfer(null, UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB)));
    }

    @Test
    void shouldNotCreateTransferWithNullSourceWalletId() {
        assertThrows(IllegalArgumentException.class, () -> new Transfer(UUID.randomUUID(), null, UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB)));
    }

    @Test
    void shouldNotCreateTransferWithNullDestinationWalletId() {
        assertThrows(IllegalArgumentException.class, () -> new Transfer(UUID.randomUUID(), UUID.randomUUID(), null,
                new Money(new BigDecimal("100.00"), Currency.BOB)));
    }

    @Test
    void shouldNotCreateTransferWithNullAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null));
    }

    @Test
    void shouldNotCreateTransferWithSameSourceAndDestinationWalletId() {
        UUID sourceId = UUID.fromString("785c4f86-01ec-4093-ba31-94f187fc1de1");
        UUID destinationId = UUID.fromString(sourceId.toString());
        assertThrows(IllegalArgumentException.class, () -> new Transfer(UUID.randomUUID(), sourceId, destinationId,
                new Money(new BigDecimal("100.00"), Currency.BOB)));
    }

    @Test
    void shouldNotCreateTransferWithZeroAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                        new Money(new BigDecimal("0.00"), Currency.BOB)));
    }

    @Test
    void shouldTransferBecomeCompletedFromPendingStatus() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        transfer.complete();
        assertEquals(TransferStatus.COMPLETED, transfer.getStatus());
    }

    @Test
    void shouldCompletedTransferHaveCompletedAt() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        transfer.complete();
        assertNotNull(transfer.getCompletedAt());
    }

    @Test
    void shouldTransferBecomeFailedFromPendingStatus() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        transfer.fail();
        assertEquals(TransferStatus.FAILED, transfer.getStatus());
    }

    @Test
    void shouldTransferBecomeReversedFromCompletedStatus() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        transfer.complete();
        assertEquals(TransferStatus.COMPLETED, transfer.getStatus());
        transfer.reverse();
        assertEquals(TransferStatus.REVERSED, transfer.getStatus());
    }

    @Test
    void shouldTransferNotBecomeCompletedFromReversedStatus() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        transfer.complete();
        transfer.reverse();
        assertEquals(TransferStatus.REVERSED, transfer.getStatus());
        assertThrows(InvalidTransferStatusTransitionException.class, transfer::complete);
    }

    @Test
    void shouldTransferNotBecomeFailedFromReversedStatus() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        transfer.complete();
        transfer.reverse();
        assertEquals(TransferStatus.REVERSED, transfer.getStatus());
        assertThrows(InvalidTransferStatusTransitionException.class, transfer::fail);
    }

    @Test
    void shouldTransferNotBecomeReversedFromReversedStatus() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        transfer.complete();
        transfer.reverse();
        assertEquals(TransferStatus.REVERSED, transfer.getStatus());
        assertThrows(InvalidTransferStatusTransitionException.class, transfer::reverse);
    }

    @Test
    void shouldTransferNotBecomeFailedOrCompletedFromCompletedStatus() {
        Transfer transfer = new Transfer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Money(new BigDecimal("100.00"), Currency.BOB));
        transfer.complete();
        assertEquals(TransferStatus.COMPLETED, transfer.getStatus());
        assertThrows(InvalidTransferStatusTransitionException.class, transfer::fail);
        assertThrows(InvalidTransferStatusTransitionException.class, transfer::complete);
    }
}
