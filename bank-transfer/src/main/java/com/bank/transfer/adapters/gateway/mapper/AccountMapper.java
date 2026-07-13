package com.bank.transfer.adapters.gateway.mapper;

import com.bank.transfer.entities.Account;
import com.bank.transfer.frameworks.db.AccountJpaEntity;

public class AccountMapper {
    public static AccountJpaEntity toJpaEntity(Account account) {
        if (account == null) return null;
        return AccountJpaEntity.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .ownerName(account.getOwnerName())
                .balance(account.getBalance())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }

    public static Account toDomainEntity(AccountJpaEntity entity) {
        if (entity == null) return null;
        return Account.builder()
                .id(entity.getId())
                .accountNumber(entity.getAccountNumber())
                .ownerName(entity.getOwnerName())
                .balance(entity.getBalance())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
