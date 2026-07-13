package com.bank.transfer.adapters.gateway.mapper;

import com.bank.transfer.entities.Transaction;
import com.bank.transfer.frameworks.db.TransactionJpaEntity;

public class TransactionMapper {
    public static TransactionJpaEntity toJpaEntity(Transaction transaction) {
        if (transaction == null) return null;
        return TransactionJpaEntity.builder()
                .id(transaction.getId())
                .sourceAccountId(transaction.getSourceAccountId())
                .destinationAccountId(transaction.getDestinationAccountId())
                .amount(transaction.getAmount())
                .referenceNumber(transaction.getReferenceNumber())
                .status(transaction.getStatus())
                .timestamp(transaction.getTimestamp())
                .build();
    }

    public static Transaction toDomainEntity(TransactionJpaEntity entity) {
        if (entity == null) return null;
        return Transaction.builder()
                .id(entity.getId())
                .sourceAccountId(entity.getSourceAccountId())
                .destinationAccountId(entity.getDestinationAccountId())
                .amount(entity.getAmount())
                .referenceNumber(entity.getReferenceNumber())
                .status(entity.getStatus())
                .timestamp(entity.getTimestamp())
                .build();
    }
}
