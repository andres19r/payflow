package com.andres19r.payflow.ledger.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.andres19r.payflow.ledger.domain.LedgerEntry;
import com.andres19r.payflow.ledger.domain.LedgerEntryRepository;
import com.andres19r.payflow.ledger.domain.LedgerEntryType;
import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.domain.Transfer;
import com.andres19r.payflow.transfer.domain.TransferRepository;
import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.UUID;

@Testcontainers
@SpringBootTest
@Transactional
public class JpaLedgerEntryRepositoryAdapterTest {
    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private TransferRepository transferRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private SpringDataLedgerEntryRepository springDataLedgerEntryRepository;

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
    void shouldSaveLedgerEntryForTransfer() {
        UUID sourceId = UUID.randomUUID();
        UUID destinationId = UUID.randomUUID();

        Wallet source = new Wallet(sourceId, UUID.randomUUID());
        Wallet destination = new Wallet(destinationId, UUID.randomUUID());

        walletRepository.save(source);
        walletRepository.save(destination);

        Transfer transfer = new Transfer(
                UUID.randomUUID(),
                sourceId,
                destinationId,
                new Money(new BigDecimal("40.00"), Currency.BOB)
        );
        transferRepository.save(transfer);

        LedgerEntry ledgerEntry = new LedgerEntry(
                UUID.randomUUID(),
                sourceId,
                transfer.getId(),
                LedgerEntryType.DEBIT,
                new Money(new BigDecimal("40.00"), Currency.BOB)
        );
        ledgerEntryRepository.save(ledgerEntry);

        LedgerEntryJpaEntity saved = springDataLedgerEntryRepository.findById(ledgerEntry.getId()).orElseThrow();

        assertEquals(ledgerEntry.getId(), saved.getId());
        assertEquals(sourceId, saved.getWalletId());
        assertEquals(transfer.getId(), saved.getTransferId());
        assertEquals(LedgerEntryType.DEBIT, saved.getType());
        assertEquals(new BigDecimal("40.00"), saved.getAmount());
        assertEquals(Currency.BOB, saved.getCurrency());
        assertNotNull(saved.getCreatedAt());
    }
}
