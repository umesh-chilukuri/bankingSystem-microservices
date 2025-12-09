package com.example.transactionservice.service;


import com.example.transactionservice.client.NotificationFeignClient;
import com.example.transactionservice.dto.AccountDto;
import com.example.transactionservice.dto.NotificationRequest;
import com.example.transactionservice.exception.AccountNotFoundException;
import com.example.transactionservice.exception.AccountServiceUnavailableException;
import com.example.transactionservice.model.Transaction;
import com.example.transactionservice.repository.TransactionRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountClientService accountClientService;
    private final RestTemplate restTemplate;
    private final NotificationFeignClient notificationClient;

    private final Logger logger = LoggerFactory.getLogger(TransactionService.class);

    public TransactionService(TransactionRepository transactionRepository,
                              AccountClientService accountClientService,
                              RestTemplate restTemplate,
                              NotificationFeignClient notificationClient) {
        this.transactionRepository = transactionRepository;
        this.accountClientService = accountClientService;
        this.restTemplate = restTemplate;
        this.notificationClient = notificationClient;
    }

    // ------------------- Deposit -------------------
    public Transaction deposit(String accountNumber, Double amount) {
        if (amount == null || amount <= 0)
            throw new IllegalArgumentException("Amount must be > 0");

        AccountDto acc = accountClientService.getAccount(accountNumber);
            System.out.println("Account fetched: " + acc);
        Double newBalance = acc.getBalance() + amount;

        restTemplate.put(
                "http://account-service/api/accounts/{acct}/balance?balance={bal}",
                null, accountNumber, newBalance
        );

        Transaction txn = new Transaction();
        txn.setTransactionId(generateTxnId());
        txn.setType("DEPOSIT");
        txn.setAmount(amount);
        txn.setTimestamp(Instant.now());
        txn.setStatus("SUCCESS");
        txn.setDestinationAccount(accountNumber);

        return transactionRepository.save(txn);
    }

    // ------------------- Withdraw -------------------
    public Transaction withdraw(String accountNumber, Double amount) {

        if (amount == null || amount <= 0)
            throw new IllegalArgumentException("Amount must be > 0");

        AccountDto acc = accountClientService.getAccount(accountNumber);

        if (acc.getBalance() < amount)
            throw new IllegalArgumentException("Insufficient balance");

        Double newBalance = acc.getBalance() - amount;

        restTemplate.put(
                "http://account-service/api/accounts/{acct}/balance?balance={bal}",
                null, accountNumber, newBalance
        );

        Transaction txn = new Transaction();
        txn.setTransactionId(generateTxnId());
        txn.setType("WITHDRAW");
        txn.setAmount(amount);
        txn.setTimestamp(Instant.now());
        txn.setStatus("SUCCESS");
        txn.setSourceAccount(accountNumber);

        return transactionRepository.save(txn);
    }

    // ------------------- Transfer -------------------
    public Transaction transfer(String fromAccount, String toAccount, Double amount) {

        if (amount == null || amount <= 0)
            throw new IllegalArgumentException("Amount must be > 0");

        AccountDto src = accountClientService.getAccount(fromAccount);
        AccountDto dst = accountClientService.getAccount(toAccount);

        if (src.getBalance() < amount)
            throw new IllegalArgumentException("Insufficient balance");

        Double newSrcBal = src.getBalance() - amount;
        Double newDstBal = dst.getBalance() + amount;

        restTemplate.put(
                "http://account-service/api/accounts/{acct}/balance?balance={bal}",
                null, fromAccount, newSrcBal
        );

        restTemplate.put(
                "http://account-service/api/accounts/{acct}/balance?balance={bal}",
                null, toAccount, newDstBal
        );

        Transaction txn = new Transaction();
        txn.setTransactionId(generateTxnId());
        txn.setType("TRANSFER");
        txn.setAmount(amount);
        txn.setTimestamp(Instant.now());
        txn.setStatus("SUCCESS");
        txn.setSourceAccount(fromAccount);
        txn.setDestinationAccount(toAccount);

        return transactionRepository.save(txn);
    }
    // ======================================================
    // GET TRANSACTIONS FOR ACCOUNT
    // ======================================================
    public List<Transaction> getTransactionsForAccount(String accountNumber) {
        return transactionRepository.findBySourceAccountOrDestinationAccount(accountNumber, accountNumber);
    }

    private String generateTxnId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
