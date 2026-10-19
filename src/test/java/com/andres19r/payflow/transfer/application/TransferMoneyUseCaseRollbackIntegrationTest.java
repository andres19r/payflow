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
import com.andres19r.payflow.transfer.infrastructure.persistence.SpringDataTransferRepository;
import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.UUID;

@Testcontainers
@SpringBootTest
public class TransferMoneyUseCaseRollbackIntegrationTest {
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
