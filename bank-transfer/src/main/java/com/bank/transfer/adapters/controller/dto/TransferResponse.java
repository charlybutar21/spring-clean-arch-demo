package com.bank.transfer.adapters.controller.dto;

import com.bank.transfer.entities.Transaction;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransferResponse {
    private String referenceNumber;
    private BigDecimal amount;
    private Transaction.TransactionStatus status;
    private LocalDateTime timestamp;

    public static TransferResponse from(Transaction transaction) {
        if (transaction == null) return null;
        return TransferResponse.builder()
                .referenceNumber(transaction.getReferenceNumber())
                .amount(transaction.getAmount())
                .status(transaction.getStatus())
                .timestamp(transaction.getTimestamp())
                .build();
    }
}
