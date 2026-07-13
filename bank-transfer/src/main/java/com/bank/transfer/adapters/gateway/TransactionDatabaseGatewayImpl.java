package com.bank.transfer.adapters.gateway;

import com.bank.transfer.usecases.TransactionGateway;
import com.bank.transfer.entities.Transaction;
import com.bank.transfer.frameworks.db.TransactionJpaEntity;
import com.bank.transfer.adapters.gateway.mapper.TransactionMapper;
import com.bank.transfer.frameworks.db.TransactionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransactionDatabaseGatewayImpl implements TransactionGateway {

    private final TransactionJpaRepository repository;

    @Override
    public Transaction save(Transaction transaction) {
        TransactionJpaEntity entity = TransactionMapper.toJpaEntity(transaction);
        TransactionJpaEntity savedEntity = repository.save(entity);
        return TransactionMapper.toDomainEntity(savedEntity);
    }
}
