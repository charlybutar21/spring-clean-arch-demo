package com.bank.transfer.usecases;

import com.bank.transfer.entities.Transaction;

public interface TransferMoneyInputBoundary {
    Transaction transferMoney(TransferMoneyRequestModel command);
}
