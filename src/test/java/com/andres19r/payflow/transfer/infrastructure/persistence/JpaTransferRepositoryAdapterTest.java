package com.andres19r.payflow.transfer.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.*;

import com.andres19r.payflow.ledger.domain.LedgerEntryRepository;
import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.domain.Transfer;
import com.andres19r.payflow.transfer.domain.TransferRepository;
import com.andres19r.payflow.transfer.domain.TransferStatus;
import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.UUID;

@Testcontainers
@SpringBootTest
@Transactional
public class JpaTransferRepositoryAdapterTest {
    @MockitoBean
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private TransferRepository transferRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private SpringDataTransferRepository springDataTransferRepository;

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
    void shouldSaveAPendingTransfer() {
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

        TransferJpaEntity saved = springDataTransferRepository.findById(transfer.getId()).orElseThrow();

        assertEquals(transfer.getId(), saved.getId());
        assertEquals(sourceId, saved.getSourceWalletId());
        assertEquals(destinationId, saved.getDestinationWalletId());
        assertEquals(new BigDecimal("40.00"), saved.getAmount());
        assertEquals(Currency.BOB, saved.getCurrency());
        assertEquals(TransferStatus.PENDING, saved.getStatus());
        assertNull(saved.getCompletedAt());
    }

    @Test
    void shouldRejectTransferWhenWalletsDoNotExist() {
        UUID sourceWalletId = UUID.randomUUID();
        UUID destinationWalletId = UUID.randomUUID();

        Transfer transfer = new Transfer(
                UUID.randomUUID(),
                sourceWalletId,
                destinationWalletId,
                new Money(new BigDecimal("40.00"), Currency.BOB)
        );

        assertThrows(DataIntegrityViolationException.class, () -> {
            transferRepository.save(transfer);
            springDataTransferRepository.flush();
        });
    }
}
