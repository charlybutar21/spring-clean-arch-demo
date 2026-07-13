package com.bank.transfer.usecases;

import com.bank.transfer.entities.Transaction;

public interface TransactionGateway {
    Transaction save(Transaction transaction);
}
