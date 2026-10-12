package com.andres19r.payflow.transfer.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.andres19r.payflow.ledger.domain.LedgerEntry;
import com.andres19r.payflow.ledger.domain.LedgerEntryType;
import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.application.exception.WalletNotFoundException;
import com.andres19r.payflow.transfer.application.support.InMemoryLedgerEntryRepository;
import com.andres19r.payflow.transfer.application.support.InMemoryTransferRepository;
import com.andres19r.payflow.transfer.application.support.InMemoryWalletRepository;
import com.andres19r.payflow.transfer.domain.Transfer;
import com.andres19r.payflow.transfer.domain.TransferStatus;
import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.exception.InsufficientBalanceException;
import com.andres19r.payflow.wallet.domain.exception.WalletNotActiveException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

public class TransferMoneyUseCaseTest {
    private InMemoryWalletRepository walletRepository;
    private InMemoryTransferRepository transferRepository;
    private InMemoryLedgerEntryRepository ledgerEntryRepository;
    private TransferMoneyUseCase transferMoneyUseCase;

    private static final UUID SOURCE_WALLET_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID DESTINATION_WALLET_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");

    @BeforeEach
    void setUp() {
        walletRepository = new InMemoryWalletRepository();
        transferRepository = new InMemoryTransferRepository();
        ledgerEntryRepository = new InMemoryLedgerEntryRepository();
        transferMoneyUseCase = new TransferMoneyUseCase(walletRepository, transferRepository, ledgerEntryRepository);
    }

    @Test
    void shouldCompleteAllStepsInASuccessfulTransfer() {

        Wallet source = new Wallet(SOURCE_WALLET_ID, UUID.randomUUID());
        source.credit(new Money(new BigDecimal("100.00"), Currency.BOB));
        Wallet destination = new Wallet(DESTINATION_WALLET_ID, UUID.randomUUID());

        walletRepository.save(source);
        walletRepository.save(destination);

        Transfer transfer = this.transferMoneyUseCase.execute(
                SOURCE_WALLET_ID,
                DESTINATION_WALLET_ID,
                new Money(new BigDecimal("40.00"), Currency.BOB));

        Wallet wallet1 =
                this.walletRepository.findById(SOURCE_WALLET_ID).orElseThrow();
        Wallet wallet2 =
                this.walletRepository.findById(DESTINATION_WALLET_ID).orElseThrow();
        LedgerEntry ledgerEntryDebit = this.ledgerEntryRepository.getSavedLedgerEntries().get(0);
        LedgerEntry ledgerEntryCredit = this.ledgerEntryRepository.getSavedLedgerEntries().get(1);

        assertEquals(new BigDecimal("60.00"), wallet1.getBalance().amount());
        assertEquals(new BigDecimal("40.00"), wallet2.getBalance().amount());
        assertEquals(TransferStatus.COMPLETED, transfer.getStatus());
        assertEquals(1, transferRepository.getSavedTransfers().size());
        assertEquals(2, ledgerEntryRepository.getSavedLedgerEntries().size());
        assertEquals(SOURCE_WALLET_ID, ledgerEntryDebit.getWalletId());
        assertEquals(DESTINATION_WALLET_ID, ledgerEntryCredit.getWalletId());
        assertEquals(new BigDecimal("40.00"), ledgerEntryDebit.getAmount().amount());
        assertEquals(new BigDecimal("40.00"), ledgerEntryCredit.getAmount().amount());
        assertEquals(LedgerEntryType.DEBIT, ledgerEntryDebit.getType());
        assertEquals(LedgerEntryType.CREDIT, ledgerEntryCredit.getType());
    }

    @Test
    void shouldNotCompleteTransferIfSourceWalletNotFound() {
        Wallet destination = new Wallet(DESTINATION_WALLET_ID, UUID.randomUUID());
        walletRepository.save(destination);

        assertThrows(WalletNotFoundException.class, () -> this.transferMoneyUseCase.execute(
                SOURCE_WALLET_ID,
                DESTINATION_WALLET_ID,
                new Money(new BigDecimal("40.00"), Currency.BOB)));
        assertEquals(0, transferRepository.getSavedTransfers().size());
        assertEquals(0, ledgerEntryRepository.getSavedLedgerEntries().size());
    }

    @Test
    void shouldNotCompleteTransferIfDestinationWalletNotFound() {
        Wallet source = new Wallet(SOURCE_WALLET_ID, UUID.randomUUID());
        walletRepository.save(source);

        assertThrows(WalletNotFoundException.class, () -> this.transferMoneyUseCase.execute(
                SOURCE_WALLET_ID,
                DESTINATION_WALLET_ID,
                new Money(new BigDecimal("40.00"), Currency.BOB)));
        assertEquals(0, transferRepository.getSavedTransfers().size());
        assertEquals(0, ledgerEntryRepository.getSavedLedgerEntries().size());
    }

    @Test
    void shouldNotCompleteTransferIfSourceWalletHasInsufficientFunds() {
        Wallet source = new Wallet(SOURCE_WALLET_ID, UUID.randomUUID());
        source.credit(new Money(new BigDecimal("30.00"), Currency.BOB));
        Wallet destination = new Wallet(DESTINATION_WALLET_ID, UUID.randomUUID());

        walletRepository.save(source);
        walletRepository.save(destination);

        assertThrows(InsufficientBalanceException.class, () -> this.transferMoneyUseCase.execute(
                SOURCE_WALLET_ID,
                DESTINATION_WALLET_ID,
                new Money(new BigDecimal("40.00"), Currency.BOB)));
        assertEquals(0, transferRepository.getSavedTransfers().size());
        assertEquals(0, ledgerEntryRepository.getSavedLedgerEntries().size());
        assertEquals(new BigDecimal("30.00"), source.getBalance().amount());
        assertEquals(new BigDecimal("0.00"), destination.getBalance().amount());
    }

    @Test
    void shouldNotCompleteTransferIfSourceWalletIsBlocked() {
        Wallet source = new Wallet(SOURCE_WALLET_ID, UUID.randomUUID());
        source.credit(new Money(new BigDecimal("100.00"), Currency.BOB));
        source.block();
        Wallet destination = new Wallet(DESTINATION_WALLET_ID, UUID.randomUUID());

        walletRepository.save(source);
        walletRepository.save(destination);

        assertThrows(WalletNotActiveException.class, () -> this.transferMoneyUseCase.execute(
                SOURCE_WALLET_ID,
                DESTINATION_WALLET_ID,
                new Money(new BigDecimal("40.00"), Currency.BOB)));
        assertEquals(new BigDecimal("100.00"), source.getBalance().amount());
        assertEquals(new BigDecimal("0.00"), destination.getBalance().amount());
        assertEquals(0, transferRepository.getSavedTransfers().size());
        assertEquals(0, ledgerEntryRepository.getSavedLedgerEntries().size());
    }

    @Test
    void shouldNotCompleteTransferIfDestinationWalletIsBlocked() {
        Wallet source = new Wallet(SOURCE_WALLET_ID, UUID.randomUUID());
        source.credit(new Money(new BigDecimal("100.00"), Currency.BOB));
        Wallet destination = new Wallet(DESTINATION_WALLET_ID, UUID.randomUUID());
        destination.block();

        walletRepository.save(source);
        walletRepository.save(destination);

        assertThrows(WalletNotActiveException.class, () -> this.transferMoneyUseCase.execute(
                SOURCE_WALLET_ID,
                DESTINATION_WALLET_ID,
                new Money(new BigDecimal("40.00"), Currency.BOB)));
        assertEquals(new BigDecimal("100.00"), source.getBalance().amount());
        assertEquals(new BigDecimal("0.00"), destination.getBalance().amount());
        assertEquals(0, transferRepository.getSavedTransfers().size());
        assertEquals(0, ledgerEntryRepository.getSavedLedgerEntries().size());
    }
}
