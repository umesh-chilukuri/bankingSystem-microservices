package com.example.transactionservice.service;

import com.example.transactionservice.dto.AccountDto;
import com.example.transactionservice.exception.AccountServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AccountClientService {

    private final RestTemplate restTemplate;
    private final Logger logger = LoggerFactory.getLogger(AccountClientService.class);
    private static final String ACCOUNT_CB = "accountServiceCB";

    public AccountClientService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = ACCOUNT_CB, fallbackMethod = "fallbackAccount")
    @Retry(name = "accountServiceRetry")
    public AccountDto getAccount(String accNo) {
        logger.info("Calling Account Service for account {}", accNo);

        try {
            return restTemplate.getForObject(
                    "http://account-service/api/accounts/{accNo}",
                    AccountDto.class,
                    accNo
            );
        }
        catch (Exception ex) {
            // Convert LoadBalancer exception into something CB understands
            throw new RuntimeException("Account service unavailable: " + ex.getMessage(), ex);
        }
    }

    // ---------------- Fallback -----------------
    public AccountDto fallbackAccount(String accNo, Throwable ex) {
        logger.error("Account service DOWN for {} - {}", accNo, ex.getMessage());

        // Throw custom exception handled by your GlobalExceptionHandler
        throw new AccountServiceUnavailableException(
                "Account service is down. Please try again later."
        );
    }
}