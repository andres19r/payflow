package com.andres19r.payflow.ledger.infrastructure.persistence;

import com.andres19r.payflow.ledger.domain.LedgerEntry;
import com.andres19r.payflow.ledger.domain.LedgerEntryRepository;

import org.springframework.stereotype.Repository;

@Repository
public class JpaLedgerEntryRepositoryAdapter implements LedgerEntryRepository {
    private final SpringDataLedgerEntryRepository springDataLedgerEntryRepository;
    private final LedgerEntryPersistenceMapper mapper;

    public JpaLedgerEntryRepositoryAdapter(SpringDataLedgerEntryRepository springDataLedgerEntryRepository,
                                           LedgerEntryPersistenceMapper mapper) {
        this.springDataLedgerEntryRepository = springDataLedgerEntryRepository;
        this.mapper = mapper;
    }

    @Override
    public void save(LedgerEntry entry) {
        LedgerEntryJpaEntity entity = mapper.toJpa(entry);
        springDataLedgerEntryRepository.save(entity);
    }
}
