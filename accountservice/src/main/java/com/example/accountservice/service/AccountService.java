package com.example.accountservice.service;

import com.example.accountservice.dto.CreateAccountRequest;
import com.example.accountservice.exception.AccountNotFoundException;
import com.example.accountservice.model.Account;
import com.example.accountservice.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Random;

    @Service
    public class AccountService {
        private final AccountRepository accountRepository;
        private final Logger logger = LoggerFactory.getLogger(AccountService.class);

        public AccountService(AccountRepository accountRepository) {
            this.accountRepository = accountRepository;
        }

        public Account createAccount(CreateAccountRequest req) {
            String accNum = generateAccountNumber(req.getHolderName());
            Account account = new Account();
            account.setAccountNumber(accNum);
            account.setHolderName(req.getHolderName());
            account.setBalance(0.0);
            account.setStatus("ACTIVE");
            Account saved = accountRepository.save(account);
            logger.info("Created account {} for {}", saved.getAccountNumber(), saved.getHolderName());
            return saved;
        }

        public Account getByAccountNumber(String accountNumber) {
            return accountRepository.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
        }

        public Account updateBalance(String accountNumber, Double balance) {
            Account acc = getByAccountNumber(accountNumber);
            acc.setBalance(balance);
            Account saved = accountRepository.save(acc);
            logger.info("Updated balance for {} newBalance={}", accountNumber, balance);
            return saved;
        }

        public void deleteAccount(String accountNumber) {
            Account acc = getByAccountNumber(accountNumber);
            accountRepository.delete(acc);
            logger.info("Deleted account {}", accountNumber);
        }

        private String generateAccountNumber(String holderName) {
            String initials = holderName.replaceAll("[^A-Za-z]", "").toUpperCase();
            if (initials.length() < 3) initials = (initials + "XXX").substring(0, 3);
            else initials = initials.substring(0, 3);
            int n = new Random().nextInt(9000) + 1000;
            String acc = initials + n;
            while (accountRepository.existsByAccountNumber(acc)) {
                n = new Random().nextInt(9000) + 1000;
                acc = initials + n;
            }
            return acc;
        }
    }

