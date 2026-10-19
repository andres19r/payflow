package com.andres19r.payflow.transfer.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andres19r.payflow.ledger.domain.LedgerEntryType;
import com.andres19r.payflow.ledger.infrastructure.persistence.LedgerEntryJpaEntity;
import com.andres19r.payflow.ledger.infrastructure.persistence.SpringDataLedgerEntryRepository;
import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.domain.Transfer;
import com.andres19r.payflow.transfer.domain.TransferStatus;
import com.andres19r.payflow.transfer.infrastructure.persistence.SpringDataTransferRepository;
import com.andres19r.payflow.transfer.infrastructure.persistence.TransferJpaEntity;
import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.UUID;

@Testcontainers
@SpringBootTest
public class TransferMoneyUseCaseIntegrationTest {
    @Autowired
    private TransferMoneyUseCase useCase;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private SpringDataTransferRepository transferJpaRepository;

    @Autowired
    private SpringDataLedgerEntryRepository ledgerJpaRepository;


    @Container
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("payflow_test")
                    .withUsername("payflow")
                    .withPassword("payflow");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                postgres::getJdbcUrl
        );
        registry.add(
                "spring.datasource.username",
                postgres::getUsername
        );
        registry.add(
                "spring.datasource.password",
                postgres::getPassword
        );
    }

    @Test
    void shouldCompleteTheTransferSuccessfully() {
        UUID sourceId = UUID.randomUUID();
        UUID destinationId = UUID.randomUUID();

        Wallet source = new Wallet(sourceId, UUID.randomUUID());
        source.credit(new Money(new BigDecimal("100.00"), Currency.BOB));
        Wallet destination = new Wallet(destinationId, UUID.randomUUID());

        walletRepository.save(source);
        walletRepository.save(destination);

        Transfer transfer = this.useCase.execute(
                sourceId,
                destinationId,
                new Money(new BigDecimal("40.00"), Currency.BOB)
        );

        Wallet sourceWallet = walletRepository.findById(sourceId).orElseThrow();
        Wallet destinationWallet = walletRepository.findById(destinationId).orElseThrow();
        TransferJpaEntity savedTransfer = transferJpaRepository.findById(transfer.getId()).orElseThrow();
        var ledgerEntries = this.ledgerJpaRepository.findAll();

        LedgerEntryJpaEntity debit = ledgerEntries.stream()
                .filter(entry -> entry.getType() == LedgerEntryType.DEBIT)
                .findFirst()
                .orElseThrow();
        LedgerEntryJpaEntity credit = ledgerEntries.stream()
                .filter(entry -> entry.getType() == LedgerEntryType.CREDIT)
                .findFirst()
                .orElseThrow();

        assertEquals(new BigDecimal("60.00"), sourceWallet.getBalance().amount());
        assertEquals(new BigDecimal("40.00"), destinationWallet.getBalance().amount());
        assertEquals(2, ledgerEntries.size());
        assertEquals(transfer.getId(), debit.getTransferId());
        assertEquals(transfer.getId(), credit.getTransferId());
        assertEquals(LedgerEntryType.DEBIT, debit.getType());
        assertEquals(LedgerEntryType.CREDIT, credit.getType());
        assertEquals(new BigDecimal("40.00"), debit.getAmount());
        assertEquals(new BigDecimal("40.00"), credit.getAmount());
        assertEquals(TransferStatus.COMPLETED, savedTransfer.getStatus());
    }
}
