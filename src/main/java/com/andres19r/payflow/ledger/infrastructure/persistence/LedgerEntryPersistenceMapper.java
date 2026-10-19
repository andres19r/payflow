package com.andres19r.payflow.ledger.infrastructure.persistence;

import com.andres19r.payflow.ledger.domain.LedgerEntry;
import com.andres19r.payflow.shared.domain.Money;

import org.springframework.stereotype.Component;

@Component
public class LedgerEntryPersistenceMapper {

    public LedgerEntryJpaEntity toJpa(LedgerEntry ledgerEntry) {
        return new LedgerEntryJpaEntity(
                ledgerEntry.getId(),
                ledgerEntry.getWalletId(),
                ledgerEntry.getTransferId(),
                ledgerEntry.getType(),
                ledgerEntry.getAmount().amount(),
                ledgerEntry.getAmount().currency(),
                ledgerEntry.getCreatedAt()
        );
    }

    public LedgerEntry toDomain(LedgerEntryJpaEntity entity) {
        Money amount = new Money(entity.getAmount(), entity.getCurrency());
        return LedgerEntry.restore(
                entity.getId(),
                entity.getWalletId(),
                entity.getTransferId(),
                entity.getType(),
                amount,
                entity.getCreatedAt()
        );
    }
}
