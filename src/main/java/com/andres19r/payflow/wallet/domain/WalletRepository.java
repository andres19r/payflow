package com.andres19r.payflow.wallet.domain;

import java.util.Optional;
import java.util.UUID;

public interface WalletRepository {
    Optional<Wallet> findById(UUID id);

    void save(Wallet wallet);
}
