package com.andres19r.payflow.transfer.infrastructure.persistence;

import com.andres19r.payflow.transfer.domain.Transfer;
import com.andres19r.payflow.transfer.domain.TransferRepository;

import org.springframework.stereotype.Repository;

@Repository
public class JpaTransferRepositoryAdapter implements TransferRepository {
    private final SpringDataTransferRepository repository;
    private final TransferPersistenceMapper mapper;

    public JpaTransferRepositoryAdapter(SpringDataTransferRepository repository, TransferPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }


    @Override
    public void save(Transfer transfer) {
        TransferJpaEntity entity = mapper.toJpa(transfer);
        repository.save(entity);
    }
}
