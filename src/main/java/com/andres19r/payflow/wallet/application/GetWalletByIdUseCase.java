package com.andres19r.payflow.wallet.application;

import com.andres19r.payflow.transfer.application.exception.WalletNotFoundException;
import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetWalletByIdUseCase {
    private final WalletRepository walletRepository;

    public GetWalletByIdUseCase(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional(readOnly = true)
    public Wallet execute(UUID walletId) {
        return walletRepository.findById(walletId).orElseThrow(() -> new WalletNotFoundException(walletId));
    }
}
