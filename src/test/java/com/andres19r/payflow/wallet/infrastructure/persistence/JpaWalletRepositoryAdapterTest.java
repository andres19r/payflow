package com.andres19r.payflow.wallet.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;
import com.andres19r.payflow.wallet.domain.WalletStatus;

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
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;


@Testcontainers
@SpringBootTest
@Transactional
public class JpaWalletRepositoryAdapterTest {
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

    @Autowired
    private WalletRepository walletRepository;

    private void assertInstantEqualsWithinMicrosecond(Instant expected, Instant actual) {
        Duration difference = Duration.between(expected, actual).abs();
        assertTrue(difference.compareTo(Duration.ofNanos(1_000)) <= 0,
                () -> "Expected " + expected + " but was " + actual);
    }

    @Test
    void shouldSaveAndFindWallet() {
        UUID walletId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        Wallet wallet = new Wallet(walletId, customerId);
        wallet.credit(new Money(new BigDecimal("100.00"), Currency.BOB));

        walletRepository.save(wallet);
        Optional<Wallet> result = walletRepository.findById(walletId);

        assertTrue(result.isPresent());

        Wallet restored = result.get();

        assertEquals(walletId, restored.getId());
        assertEquals(customerId, restored.getCustomerId());
        assertEquals(new Money(new BigDecimal("100.00"), Currency.BOB), restored.getBalance());
        assertEquals(WalletStatus.ACTIVE, restored.getStatus());

        assertInstantEqualsWithinMicrosecond(wallet.getCreatedAt(), restored.getCreatedAt());
        assertInstantEqualsWithinMicrosecond(wallet.getUpdatedAt(), restored.getUpdatedAt());
    }

    @Test
    void shouldSaveWalletAndCreditCorrectly() {
        UUID walletId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        Wallet wallet = new Wallet(walletId, customerId);
        wallet.credit(new Money(new BigDecimal("100.00"), Currency.BOB));

        walletRepository.save(wallet);
        wallet.debit(new Money(new BigDecimal("40.00"), Currency.BOB));
        walletRepository.save(wallet);
        Wallet restored = walletRepository.findById(walletId).orElseThrow();
        assertEquals(new Money(new BigDecimal("60.00"), Currency.BOB), restored.getBalance());
    }

    @Test
    void shouldReturnEmptyWhenWalletDoesNotExist() {
        Optional<Wallet> result = walletRepository.findById(UUID.randomUUID());
        assertTrue(result.isEmpty());
    }
}
