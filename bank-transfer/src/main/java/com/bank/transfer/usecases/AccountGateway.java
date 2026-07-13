package com.bank.transfer.usecases;

import com.bank.transfer.entities.Account;
import java.util.Optional;
import java.util.UUID;

public interface AccountGateway {
    Optional<Account> findById(UUID id);
    Optional<Account> findByAccountNumber(String accountNumber);
    Account save(Account account);
}
