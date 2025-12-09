package com.example.accountservice.controller;

import com.example.accountservice.dto.CreateAccountRequest;
import com.example.accountservice.model.Account;
import com.example.accountservice.service.AccountService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AccountService accountService;

    // ---------------------------------------------------------
    // CREATE ACCOUNT
    // ---------------------------------------------------------
    @Test
    void testCreateAccount() throws Exception {

        // DTO accepts ONLY holderName
        CreateAccountRequest req = new CreateAccountRequest();
        req.setHolderName("Umesh");

        Account created = new Account();
        created.setId("1");
        created.setAccountNumber("UME1234"); // generated in service
        created.setHolderName("Umesh");
        created.setBalance(0.0);
        created.setStatus("ACTIVE");
        created.setCreatedAt(Instant.now());
        created.setTransactions(new ArrayList<>());

        Mockito.when(accountService.createAccount(any(CreateAccountRequest.class)))
                .thenReturn(created);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("UME1234"))
                .andExpect(jsonPath("$.holderName").value("Umesh"))
                .andExpect(jsonPath("$.balance").value(0.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    // ---------------------------------------------------------
    // GET ACCOUNT
    // ---------------------------------------------------------
    @Test
    void testGetAccount() throws Exception {

        Account acc = new Account();
        acc.setId("1");
        acc.setAccountNumber("UME1234");
        acc.setHolderName("Umesh");
        acc.setBalance(5000.0);
        acc.setStatus("ACTIVE");
        acc.setCreatedAt(Instant.now());
        acc.setTransactions(new ArrayList<>());

        Mockito.when(accountService.getByAccountNumber("UME1234"))
                .thenReturn(acc);

        mockMvc.perform(get("/api/accounts/UME1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("UME1234"))
                .andExpect(jsonPath("$.holderName").value("Umesh"))
                .andExpect(jsonPath("$.balance").value(5000.0));
    }

    // ---------------------------------------------------------
    // UPDATE BALANCE
    // ---------------------------------------------------------
    @Test
    void testUpdateBalance() throws Exception {

        Account updated = new Account();
        updated.setId("1");
        updated.setAccountNumber("UME1234");
        updated.setHolderName("Umesh");
        updated.setBalance(9000.0);
        updated.setStatus("ACTIVE");
        updated.setCreatedAt(Instant.now());
        updated.setTransactions(new ArrayList<>());

        Mockito.when(accountService.updateBalance(eq("UME1234"), eq(9000.0)))
                .thenReturn(updated);

        mockMvc.perform(put("/api/accounts/UME1234/balance")
                        .param("balance", "9000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(9000.0));
    }

    // ---------------------------------------------------------
    // DELETE ACCOUNT
    // ---------------------------------------------------------
    @Test
    void testDeleteAccount() throws Exception {

        Mockito.doNothing().when(accountService).deleteAccount("UME1234");

        mockMvc.perform(delete("/api/accounts/UME1234"))
                .andExpect(status().isOk());
    }
/*
    // ---------------------------------------------------------
    // VALIDATION FAILURE (holderName empty)
    // ---------------------------------------------------------
    @Test
    void testCreateAccountValidationFailure() throws Exception {

        CreateAccountRequest invalidReq = new CreateAccountRequest("");
        // holderName="", violates @NotBlank

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidReq)))
                .andExpect(status().isBadRequest());
    }*/
}