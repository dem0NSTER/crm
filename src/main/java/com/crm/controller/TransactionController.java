package com.crm.controller;

import com.crm.model.dto.transactions.TransactionRequest;
import com.crm.model.dto.transactions.TransactionResponse;
import com.crm.model.mapper.TransactionMapper;
import com.crm.service.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@Validated
public class TransactionController {

    final private TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping()
    public ResponseEntity<TransactionResponse> createTransaction(
            @RequestBody @Valid TransactionRequest transactionRequest
    ) {
        TransactionResponse response = transactionService.CreateTransaction(transactionRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping()
    public ResponseEntity<List<TransactionResponse>> getTransactions() {
        List<TransactionResponse> response = transactionService.findAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> GetTransactionById(
            @PathVariable @Positive(message = "invalid id") Long id
    ) {
        TransactionResponse response = transactionService.findById(id);
        return ResponseEntity.ok(response);
    }

}
