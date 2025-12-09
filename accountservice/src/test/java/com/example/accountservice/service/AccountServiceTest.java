package com.example.accountservice.service;

import com.example.accountservice.dto.CreateAccountRequest;
import com.example.accountservice.exception.AccountNotFoundException;
import com.example.accountservice.model.Account;
import com.example.accountservice.repository.AccountRepository;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@SpringBootTest
class AccountServiceTest {

    @Autowired
    private AccountService accountService;

    @MockitoBean
    private AccountRepository accountRepository;  // Mocked repository

    // -------------------------------------------------------------------
    // CREATE ACCOUNT
    // -------------------------------------------------------------------
    @Test
    void testCreateAccount() {
        CreateAccountRequest req = new CreateAccountRequest("Umesh");

        // Mock unique account number generation (existsByAccountNumber check)
        Mockito.when(accountRepository.existsByAccountNumber(anyString()))
                .thenReturn(false);

        // Mock save
        Mockito.when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> {
                    Account acc = invocation.getArgument(0);
                    acc.setId("1");
                    return acc;
                });

        Account created = accountService.createAccount(req);

        assertNotNull(created);
        assertEquals("Umesh", created.getHolderName());
        assertEquals("ACTIVE", created.getStatus());
        assertEquals(0.0, created.getBalance());
        assertNotNull(created.getAccountNumber());
    }

    // -------------------------------------------------------------------
    // GET BY ACCOUNT NUMBER
    // -------------------------------------------------------------------
    @Test
    void testGetByAccountNumberSuccess() {
        Account acc = new Account();
        acc.setAccountNumber("UME1234");
        acc.setHolderName("Umesh");

        Mockito.when(accountRepository.findByAccountNumber("UME1234"))
                .thenReturn(Optional.of(acc));

        Account result = accountService.getByAccountNumber("UME1234");

        assertEquals("UME1234", result.getAccountNumber());
        assertEquals("Umesh", result.getHolderName());
    }

    @Test
    void testGetByAccountNumberNotFound() {
        Mockito.when(accountRepository.findByAccountNumber("INVALID"))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> accountService.getByAccountNumber("INVALID"));
    }

    // -------------------------------------------------------------------
    // UPDATE BALANCE
    // -------------------------------------------------------------------
    @Test
    void testUpdateBalance() {
        Account acc = new Account();
        acc.setAccountNumber("UME1234");
        acc.setHolderName("Umesh");
        acc.setBalance(1000.0);

        Mockito.when(accountRepository.findByAccountNumber("UME1234"))
                .thenReturn(Optional.of(acc));

        Mockito.when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account updated = accountService.updateBalance("UME1234", 9000.0);

        assertEquals(9000.0, updated.getBalance());
    }

    // -------------------------------------------------------------------
    // DELETE ACCOUNT
    // -------------------------------------------------------------------
    @Test
    void testDeleteAccount() {
        Account acc = new Account();
        acc.setAccountNumber("UME1234");

        Mockito.when(accountRepository.findByAccountNumber("UME1234"))
                .thenReturn(Optional.of(acc));

        Mockito.doNothing().when(accountRepository).delete(acc);

        assertDoesNotThrow(() -> accountService.deleteAccount("UME1234"));
    }

    @Test
    void testDeleteAccountNotFound() {
        Mockito.when(accountRepository.findByAccountNumber("WRONG"))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> accountService.deleteAccount("WRONG"));
    }
}
