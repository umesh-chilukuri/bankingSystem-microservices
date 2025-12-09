package com.example.transactionservice.controller;

import com.example.transactionservice.dto.DepositRequest;
import com.example.transactionservice.dto.TransferRequest;
import com.example.transactionservice.dto.WithdrawRequest;

import com.example.transactionservice.model.Transaction;
import com.example.transactionservice.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping("/deposit")
    public ResponseEntity<Transaction> deposit(@RequestBody DepositRequest request) {
        Transaction txn = service.deposit(request.getAccountNumber(), request.getAmount());
        return ResponseEntity.ok(txn);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Transaction> withdraw(@RequestBody WithdrawRequest request) {
        Transaction txn = service.withdraw(request.getAccountNumber(), request.getAmount());
        return ResponseEntity.ok(txn);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(@RequestBody TransferRequest request) {
        Transaction txn = service.transfer(request.getFromAccount(), request.getToAccount(), request.getAmount());
        return ResponseEntity.ok(txn);
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<Transaction>> byAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(service.getTransactionsForAccount(accountNumber));
    }
}