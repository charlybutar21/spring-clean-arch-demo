package com.bank.transfer.usecases;

import com.bank.transfer.usecases.TransferMoneyRequestModel;
import com.bank.transfer.usecases.AccountGateway;
import com.bank.transfer.usecases.TransactionGateway;
import com.bank.transfer.entities.Account;
import com.bank.transfer.entities.Transaction;
import com.bank.transfer.entities.exception.AccountNotFoundException;
import com.bank.transfer.entities.exception.InsufficientBalanceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferMoneyInteractorTest {

    @Mock
    private AccountGateway accountRepository;

    @Mock
    private TransactionGateway transactionRepository;

    @InjectMocks
    private TransferMoneyInteractor transferMoneyService;

    private Account sourceAccount;
    private Account destinationAccount;
    private TransferMoneyRequestModel command;

    @BeforeEach
    void setUp() {
        sourceAccount = Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("111")
                .balance(new BigDecimal("1000"))
                .build();

        destinationAccount = Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("222")
                .balance(new BigDecimal("500"))
                .build();

        command = new TransferMoneyRequestModel("111", "222", new BigDecimal("200"));
    }

    @Test
    void transferMoney_Success() {
        // Arrange
        when(accountRepository.findByAccountNumber("111")).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByAccountNumber("222")).thenReturn(Optional.of(destinationAccount));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Transaction result = transferMoneyService.transferMoney(command);

        // Assert
        assertNotNull(result);
        assertEquals(Transaction.TransactionStatus.SUCCESS, result.getStatus());
        assertEquals(new BigDecimal("200"), result.getAmount());
        
        assertEquals(new BigDecimal("800"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("700"), destinationAccount.getBalance());

        verify(accountRepository, times(2)).save(any(Account.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void transferMoney_ThrowsException_WhenSourceAccountNotFound() {
        // Arrange
        when(accountRepository.findByAccountNumber("111")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AccountNotFoundException.class, () -> transferMoneyService.transferMoney(command));
        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void transferMoney_ThrowsException_WhenInsufficientBalance() {
        // Arrange
        sourceAccount.setBalance(new BigDecimal("100")); // Less than 200
        when(accountRepository.findByAccountNumber("111")).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByAccountNumber("222")).thenReturn(Optional.of(destinationAccount));

        // Act & Assert
        assertThrows(InsufficientBalanceException.class, () -> transferMoneyService.transferMoney(command));
        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }
}
