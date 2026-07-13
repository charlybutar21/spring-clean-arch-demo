package com.bank.transfer.usecases;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@Builder
public class TransferMoneyRequestModel {
    private final String sourceAccountNumber;
    private final String destinationAccountNumber;
    private final BigDecimal amount;
    
    public TransferMoneyRequestModel(String sourceAccountNumber, String destinationAccountNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }
        if (sourceAccountNumber == null || sourceAccountNumber.isEmpty()) {
            throw new IllegalArgumentException("Source account number must not be empty");
        }
        if (destinationAccountNumber == null || destinationAccountNumber.isEmpty()) {
            throw new IllegalArgumentException("Destination account number must not be empty");
        }
        if (sourceAccountNumber.equals(destinationAccountNumber)) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationAccountNumber = destinationAccountNumber;
        this.amount = amount;
    }
}
