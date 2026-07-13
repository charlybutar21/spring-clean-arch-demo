package com.bank.transfer.adapters.controller;

import com.bank.transfer.usecases.TransferMoneyRequestModel;
import com.bank.transfer.usecases.TransferMoneyInputBoundary;
import com.bank.transfer.entities.Transaction;
import com.bank.transfer.adapters.controller.dto.TransferRequest;
import com.bank.transfer.adapters.controller.dto.TransferResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Management", description = "APIs for managing accounts and transfers")
public class AccountController {

    private final TransferMoneyInputBoundary transferMoneyUseCase;

    @PostMapping("/transfer")
    @Operation(summary = "Transfer money between two accounts")
    public ResponseEntity<TransferResponse> transferMoney(@Valid @RequestBody TransferRequest request) {
        TransferMoneyRequestModel command = new TransferMoneyRequestModel(
                request.getSourceAccountNumber(),
                request.getDestinationAccountNumber(),
                request.getAmount()
        );

        Transaction transaction = transferMoneyUseCase.transferMoney(command);
        
        return ResponseEntity.ok(TransferResponse.from(transaction));
    }
}
