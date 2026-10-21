package com.andres19r.payflow.wallet.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.application.support.InMemoryWalletRepository;
import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

public class CreateWalletUseCaseTest {
    private InMemoryWalletRepository walletRepository;
    private CreateWalletUseCase createWalletUseCase;

    @BeforeEach
    void setUp() {
        walletRepository = new InMemoryWalletRepository();
        createWalletUseCase = new CreateWalletUseCase(walletRepository);
    }

    @Test
    void shouldCreateWalletSuccessfully() {
        UUID customerId = UUID.randomUUID();
        Wallet saved = createWalletUseCase.execute(customerId);

        Wallet persisted = walletRepository.findById(saved.getId()).orElseThrow();
        assertNotNull(persisted);
        assertEquals(saved.getId(), persisted.getId());
        assertEquals(customerId, persisted.getCustomerId());
        assertEquals(WalletStatus.ACTIVE, saved.getStatus());
        assertEquals(Currency.BOB, persisted.getCurrency());
        assertEquals(new Money(new BigDecimal("0.00"), Currency.BOB), persisted.getBalance());
        assertEquals(customerId, saved.getCustomerId());
    }
}
