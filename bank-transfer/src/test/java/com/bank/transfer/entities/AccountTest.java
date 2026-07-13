package com.bank.transfer.entities;

import com.bank.transfer.entities.exception.InsufficientBalanceException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    void withdraw_Success_WhenBalanceIsSufficient() {
        // Arrange
        Account account = Account.builder()
                .balance(new BigDecimal("100.00"))
                .build();

        // Act
        account.withdraw(new BigDecimal("50.00"));

        // Assert
        assertEquals(new BigDecimal("50.00"), account.getBalance());
        assertNotNull(account.getUpdatedAt());
    }

    @Test
    void withdraw_ThrowsException_WhenBalanceIsInsufficient() {
        // Arrange
        Account account = Account.builder()
                .accountNumber("12345")
                .balance(new BigDecimal("50.00"))
                .build();

        // Act & Assert
        Exception exception = assertThrows(InsufficientBalanceException.class, () -> 
            account.withdraw(new BigDecimal("100.00")));
        
        assertTrue(exception.getMessage().contains("Insufficient balance"));
    }

    @Test
    void withdraw_ThrowsException_WhenAmountIsZeroOrNegative() {
        // Arrange
        Account account = Account.builder()
                .balance(new BigDecimal("100.00"))
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            account.withdraw(new BigDecimal("0.00")));
            
        assertThrows(IllegalArgumentException.class, () -> 
            account.withdraw(new BigDecimal("-10.00")));
    }

    @Test
    void deposit_Success() {
        // Arrange
        Account account = Account.builder()
                .balance(new BigDecimal("100.00"))
                .build();

        // Act
        account.deposit(new BigDecimal("50.00"));

        // Assert
        assertEquals(new BigDecimal("150.00"), account.getBalance());
        assertNotNull(account.getUpdatedAt());
    }
}
