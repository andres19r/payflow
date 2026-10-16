package com.andres19r.payflow.transfer.infrastructure.persistence;

import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.domain.Transfer;

import org.springframework.stereotype.Component;

@Component
public class TransferPersistenceMapper {

    public TransferJpaEntity toJpa(Transfer transfer) {
        return new TransferJpaEntity(
                transfer.getId(),
                transfer.getSourceWalletId(),
                transfer.getDestinationWalletId(),
                transfer.getAmount().amount(),
                transfer.getAmount().currency(),
                transfer.getStatus(),
                transfer.getCreatedAt(),
                transfer.getCompletedAt()
        );
    }

    public Transfer toDomain(TransferJpaEntity entity) {
        Money amount = new Money(entity.getAmount(), entity.getCurrency());
        return Transfer.restore(
                entity.getId(),
                entity.getSourceWalletId(),
                entity.getDestinationWalletId(),
                amount,
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getCompletedAt()
        );
    }
}
