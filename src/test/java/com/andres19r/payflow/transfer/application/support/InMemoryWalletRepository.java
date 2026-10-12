package com.andres19r.payflow.transfer.application.support;

import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryWalletRepository implements WalletRepository {
    private final Map<UUID, Wallet> wallets = new HashMap<>();

    public Optional<Wallet> findById(UUID id) {
        return Optional.ofNullable(wallets.get(id));
    }

    public void save(Wallet wallet) {
        wallets.put(wallet.getId(), wallet);
    }
}
