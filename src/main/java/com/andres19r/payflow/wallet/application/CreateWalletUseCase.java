package com.andres19r.payflow.wallet.application;

import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateWalletUseCase {
    private final WalletRepository walletRepository;

    public CreateWalletUseCase(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional
    public Wallet execute(UUID customerId) {
        UUID walletId = UUID.randomUUID();
        Wallet wallet = new Wallet(walletId, customerId);
        walletRepository.save(wallet);
        return wallet;
    }
}
