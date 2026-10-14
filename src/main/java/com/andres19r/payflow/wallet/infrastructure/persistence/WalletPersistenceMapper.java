package com.andres19r.payflow.wallet.infrastructure.persistence;

import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.wallet.domain.Wallet;

import org.springframework.stereotype.Component;

@Component
public class WalletPersistenceMapper {

    public WalletJpaEntity toJpa(Wallet wallet) {
        return new WalletJpaEntity(
                wallet.getId(),
                wallet.getCustomerId(),
                wallet.getBalance().amount(),
                wallet.getCurrency(),
                wallet.getStatus(),
                wallet.getCreatedAt(),
                wallet.getUpdatedAt()
        );
    }

    public Wallet toDomain(WalletJpaEntity entity) {
        Money balance = new Money(entity.getBalanceAmount(), entity.getCurrency());
        return Wallet.restore(
                entity.getId(),
                entity.getCustomerId(),
                balance,
                entity.getCurrency(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
