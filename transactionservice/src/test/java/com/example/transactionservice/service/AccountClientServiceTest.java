package com.example.transactionservice.service;
import com.example.transactionservice.dto.AccountDto;
import com.example.transactionservice.exception.AccountServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest
class AccountClientServiceTest {

    @Autowired
    private AccountClientService accountClientService;

    @MockitoBean
    private RestTemplate restTemplate;

    @Test
    void testGetAccount_Success() {
        String accNo = "ACC1001";

        AccountDto dto = new AccountDto();
        dto.setId("1");
        dto.setAccountNumber(accNo);
        dto.setHolderName("Umesh");
        dto.setBalance(5000.0);
        dto.setStatus("ACTIVE");

        when(restTemplate.getForObject(
                eq("http://account-service/api/accounts/{accNo}"),
                eq(AccountDto.class),
                eq(accNo)
        )).thenReturn(dto);

        AccountDto result = accountClientService.getAccount(accNo);

        assertNotNull(result);
        assertEquals(accNo, result.getAccountNumber());
        assertEquals(5000.0, result.getBalance());
    }

    @Test
    void testGetAccount_ThrowsWrappedRuntimeException() {
        String accNo = "ACC9999";

        RuntimeException restEx = new RuntimeException("Service not reachable");

        when(restTemplate.getForObject(
                eq("http://account-service/api/accounts/{accNo}"),
                eq(AccountDto.class),
                eq(accNo)
        )).thenThrow(restEx);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> accountClientService.getAccount(accNo));

        assertTrue(ex.getMessage().contains("Account service unavailable"));
        assertSame(restEx, ex.getCause());
    }

    @Test
    void testFallbackAccount_ThrowsAccountServiceUnavailableException() {
        String accNo = "ACC1001";
        Throwable cause = new RuntimeException("Down");

        AccountServiceUnavailableException ex = assertThrows(
                AccountServiceUnavailableException.class,
                () -> accountClientService.fallbackAccount(accNo, cause)
        );

        assertEquals("Account service is down. Please try again later.", ex.getMessage());
    }
}