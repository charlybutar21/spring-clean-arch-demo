package com.bank.transfer.usecases;

import com.bank.transfer.usecases.TransferMoneyRequestModel;
import com.bank.transfer.usecases.TransferMoneyInputBoundary;
import com.bank.transfer.usecases.AccountGateway;
import com.bank.transfer.usecases.TransactionGateway;
import com.bank.transfer.entities.Account;
import com.bank.transfer.entities.Transaction;
import com.bank.transfer.entities.exception.AccountNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferMoneyInteractor implements TransferMoneyInputBoundary {

    private final AccountGateway accountRepository;
    private final TransactionGateway transactionRepository;

    @Override
    @Transactional
    public Transaction transferMoney(TransferMoneyRequestModel command) {
        Account sourceAccount = accountRepository.findByAccountNumber(command.getSourceAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException("Source account not found"));
                
        Account destinationAccount = accountRepository.findByAccountNumber(command.getDestinationAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException("Destination account not found"));

        sourceAccount.withdraw(command.getAmount());
        destinationAccount.deposit(command.getAmount());

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);

        Transaction transaction = Transaction.builder()
                .id(UUID.randomUUID())
                .sourceAccountId(sourceAccount.getId())
                .destinationAccountId(destinationAccount.getId())
                .amount(command.getAmount())
                .referenceNumber("TRX-" + System.currentTimeMillis())
                .status(Transaction.TransactionStatus.SUCCESS)
                .timestamp(LocalDateTime.now())
                .build();

        return transactionRepository.save(transaction);
    }
}
