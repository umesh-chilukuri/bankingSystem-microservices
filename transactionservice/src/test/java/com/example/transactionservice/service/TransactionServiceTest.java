package com.example.transactionservice.service;




import com.example.transactionservice.dto.AccountDto;
import com.example.transactionservice.model.Transaction;
import com.example.transactionservice.repository.TransactionRepository;
import com.example.transactionservice.service.AccountClientService;
import com.example.transactionservice.service.TransactionService;
import com.example.transactionservice.client.NotificationFeignClient;



import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class TransactionServiceTest {

    @Autowired
    private TransactionService transactionService;

    @MockitoBean
    private TransactionRepository transactionRepository;

    @MockitoBean
    private AccountClientService accountClientService;

    @MockitoBean
    private RestTemplate restTemplate;

    @MockitoBean
    private NotificationFeignClient notificationClient;

    // ---------------------- DEPOSIT ----------------------
    @Test
    void testDeposit_Success() {
        String accNo = "ACC1001";
        Double amount = 1000.0;

        AccountDto account = new AccountDto();
        account.setAccountNumber(accNo);
        account.setBalance(5000.0);

        when(accountClientService.getAccount(accNo)).thenReturn(account);

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.deposit(accNo, amount);

        assertNotNull(result);
        assertEquals("DEPOSIT", result.getType());
        assertEquals(amount, result.getAmount());
        assertEquals("SUCCESS", result.getStatus());
        assertEquals(accNo, result.getDestinationAccount());

        // verify balance update call
        verify(restTemplate).put(
                eq("http://account-service/api/accounts/{acct}/balance?balance={bal}"),
                isNull(),
                eq(accNo),
                eq(6000.0)
        );
    }

    @Test
    void testDeposit_InvalidAmount_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.deposit("ACC1001", 0.0));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.deposit("ACC1001", -10.0));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.deposit("ACC1001", null));
    }

    // ---------------------- WITHDRAW ----------------------
    @Test
    void testWithdraw_Success() {
        String accNo = "ACC1001";
        Double amount = 1000.0;

        AccountDto account = new AccountDto();
        account.setAccountNumber(accNo);
        account.setBalance(5000.0);

        when(accountClientService.getAccount(accNo)).thenReturn(account);

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.withdraw(accNo, amount);

        assertNotNull(result);
        assertEquals("WITHDRAW", result.getType());
        assertEquals(amount, result.getAmount());
        assertEquals("SUCCESS", result.getStatus());
        assertEquals(accNo, result.getSourceAccount());

        verify(restTemplate).put(
                eq("http://account-service/api/accounts/{acct}/balance?balance={bal}"),
                isNull(),
                eq(accNo),
                eq(4000.0)
        );
    }

    @Test
    void testWithdraw_InsufficientBalance_ThrowsException() {
        String accNo = "ACC1001";
        Double amount = 6000.0;

        AccountDto account = new AccountDto();
        account.setAccountNumber(accNo);
        account.setBalance(5000.0);

        when(accountClientService.getAccount(accNo)).thenReturn(account);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.withdraw(accNo, amount)
        );

        assertEquals("Insufficient balance", ex.getMessage());

        verify(restTemplate, never())
                .put(anyString(), any(), any(Object[].class));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // ---------------------- TRANSFER ----------------------
    @Test
    void testTransfer_Success() {
        String fromAcc = "ACC1001";
        String toAcc = "ACC2002";
        Double amount = 1000.0;

        AccountDto src = new AccountDto();
        src.setAccountNumber(fromAcc);
        src.setBalance(5000.0);

        AccountDto dst = new AccountDto();
        dst.setAccountNumber(toAcc);
        dst.setBalance(2000.0);

        when(accountClientService.getAccount(fromAcc)).thenReturn(src);
        when(accountClientService.getAccount(toAcc)).thenReturn(dst);

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.transfer(fromAcc, toAcc, amount);

        assertNotNull(result);
        assertEquals("TRANSFER", result.getType());
        assertEquals(amount, result.getAmount());
        assertEquals("SUCCESS", result.getStatus());
        assertEquals(fromAcc, result.getSourceAccount());
        assertEquals(toAcc, result.getDestinationAccount());

        verify(restTemplate).put(
                eq("http://account-service/api/accounts/{acct}/balance?balance={bal}"),
                isNull(),
                eq(fromAcc),
                eq(4000.0)
        );

        verify(restTemplate).put(
                eq("http://account-service/api/accounts/{acct}/balance?balance={bal}"),
                isNull(),
                eq(toAcc),
                eq(3000.0)
        );
    }

    @Test
    void testTransfer_InsufficientBalance_ThrowsException() {
        String fromAcc = "ACC1001";
        String toAcc = "ACC2002";
        Double amount = 6000.0;

        AccountDto src = new AccountDto();
        src.setAccountNumber(fromAcc);
        src.setBalance(5000.0);

        AccountDto dst = new AccountDto();
        dst.setAccountNumber(toAcc);
        dst.setBalance(2000.0);

        when(accountClientService.getAccount(fromAcc)).thenReturn(src);
        when(accountClientService.getAccount(toAcc)).thenReturn(dst);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.transfer(fromAcc, toAcc, amount)
        );

        assertEquals("Insufficient balance", ex.getMessage());

        verify(restTemplate, never())
                .put(anyString(), any(), any(Object[].class));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // ---------------------- GET TXNS FOR ACCOUNT ----------------------
    @Test
    void testGetTransactionsForAccount() {
        String accNo = "ACC1001";

        Transaction t1 = new Transaction();
        t1.setTransactionId("T1");
        t1.setSourceAccount(accNo);

        Transaction t2 = new Transaction();
        t2.setTransactionId("T2");
        t2.setDestinationAccount(accNo);

        List<Transaction> list = Arrays.asList(t1, t2);

        when(transactionRepository.findBySourceAccountOrDestinationAccount(accNo, accNo))
                .thenReturn(list);

        List<Transaction> result = transactionService.getTransactionsForAccount(accNo);

        assertEquals(2, result.size());
        assertEquals("T1", result.get(0).getTransactionId());
        assertEquals("T2", result.get(1).getTransactionId());
    }
}
