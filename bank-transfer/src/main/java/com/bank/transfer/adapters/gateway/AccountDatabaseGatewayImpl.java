package com.bank.transfer.adapters.gateway;

import com.bank.transfer.usecases.AccountGateway;
import com.bank.transfer.entities.Account;
import com.bank.transfer.frameworks.db.AccountJpaEntity;
import com.bank.transfer.adapters.gateway.mapper.AccountMapper;
import com.bank.transfer.frameworks.db.AccountJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AccountDatabaseGatewayImpl implements AccountGateway {

    private final AccountJpaRepository repository;

    @Override
    public Optional<Account> findById(UUID id) {
        return repository.findById(id).map(AccountMapper::toDomainEntity);
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return repository.findByAccountNumber(accountNumber).map(AccountMapper::toDomainEntity);
    }

    @Override
    public Account save(Account account) {
        AccountJpaEntity entity = AccountMapper.toJpaEntity(account);
        AccountJpaEntity savedEntity = repository.save(entity);
        return AccountMapper.toDomainEntity(savedEntity);
    }
}
