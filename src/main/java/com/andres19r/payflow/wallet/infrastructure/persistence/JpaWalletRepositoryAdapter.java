package com.andres19r.payflow.wallet.infrastructure.persistence;

import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;

import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaWalletRepositoryAdapter implements WalletRepository {
    private final SpringDataWalletRepository springDataWalletRepository;
    private final WalletPersistenceMapper mapper;

    public JpaWalletRepositoryAdapter(SpringDataWalletRepository springDataWalletRepository,
                                      WalletPersistenceMapper mapper) {
        this.springDataWalletRepository = springDataWalletRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Wallet> findById(UUID id) {
        return springDataWalletRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public void save(Wallet wallet) {
        WalletJpaEntity entity = mapper.toJpa(wallet);
        springDataWalletRepository.save(entity);
    }

}
