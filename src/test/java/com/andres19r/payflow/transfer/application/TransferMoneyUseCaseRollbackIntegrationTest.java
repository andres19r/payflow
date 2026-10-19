package com.andres19r.payflow.transfer.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import com.andres19r.payflow.ledger.domain.LedgerEntry;
import com.andres19r.payflow.ledger.domain.LedgerEntryRepository;
import com.andres19r.payflow.ledger.infrastructure.persistence.SpringDataLedgerEntryRepository;
import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.support.PostgresIntegrationTest;
import com.andres19r.payflow.transfer.infrastructure.persistence.SpringDataTransferRepository;
import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.UUID;

public class TransferMoneyUseCaseRollbackIntegrationTest extends PostgresIntegrationTest {
    @Autowired
    private TransferMoneyUseCase useCase;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private SpringDataTransferRepository transferJpaRepository;

    @Autowired
    private SpringDataLedgerEntryRepository ledgerJpaRepository;

    @MockitoBean
    private LedgerEntryRepository ledgerEntryRepository;


    @Test
    void shouldRollbackATransferSuccessfully() {
        UUID sourceId = UUID.randomUUID();
        UUID destinationId = UUID.randomUUID();

        Wallet source = new Wallet(sourceId, UUID.randomUUID());
        source.credit(new Money(new BigDecimal("100.00"), Currency.BOB));
        Wallet destination = new Wallet(destinationId, UUID.randomUUID());

        walletRepository.save(source);
        walletRepository.save(destination);


        doThrow(new RuntimeException("Simulated ledger persistence failure"))
                .when(ledgerEntryRepository)
                .save(any(LedgerEntry.class));

        assertThrows(RuntimeException.class, () -> {
            this.useCase.execute(
                    sourceId,
                    destinationId,
                    new Money(new BigDecimal("40.00"), Currency.BOB)
            );
        });

        Wallet sourceAfterRollback = walletRepository.findById(sourceId).orElseThrow();
        Wallet destinationAfterRollback = walletRepository.findById(destinationId).orElseThrow();

        assertEquals(new BigDecimal("100.00"), sourceAfterRollback.getBalance().amount());
        assertEquals(new BigDecimal("0.00"), destinationAfterRollback.getBalance().amount());
        assertEquals(0, transferJpaRepository.count());
        assertEquals(0, ledgerJpaRepository.count());
    }
}
