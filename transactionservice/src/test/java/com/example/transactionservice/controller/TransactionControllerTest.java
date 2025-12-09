package com.example.transactionservice.controller;


import com.example.transactionservice.controller.TransactionController;
import com.example.transactionservice.dto.DepositRequest;
import com.example.transactionservice.dto.WithdrawRequest;
import com.example.transactionservice.dto.TransferRequest;
import com.example.transactionservice.model.Transaction;
import com.example.transactionservice.service.TransactionService;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TransactionService transactionService;

    // -------------------------------------------------------
    // DEPOSIT
    // -------------------------------------------------------
    @Test
    void testDeposit() throws Exception {
        DepositRequest req = new DepositRequest();
        req.setAccountNumber("ACC1001");
        req.setAmount(1000.0);

        Transaction txn = new Transaction();
        txn.setTransactionId("T1");
        txn.setType("DEPOSIT");
        txn.setAmount(1000.0);
        txn.setTimestamp(Instant.now());
        txn.setStatus("SUCCESS");
        txn.setDestinationAccount("ACC1001");

        when(transactionService.deposit("ACC1001", 1000.0))
                .thenReturn(txn);

        mockMvc.perform(post("/api/transactions/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("T1"))
                .andExpect(jsonPath("$.type").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(1000.0))
                .andExpect(jsonPath("$.destinationAccount").value("ACC1001"));
    }

    // -------------------------------------------------------
    // WITHDRAW
    // -------------------------------------------------------
    @Test
    void testWithdraw() throws Exception {
        WithdrawRequest req = new WithdrawRequest();
        req.setAccountNumber("ACC1001");
        req.setAmount(500.0);

        Transaction txn = new Transaction();
        txn.setTransactionId("T2");
        txn.setType("WITHDRAW");
        txn.setAmount(500.0);
        txn.setTimestamp(Instant.now());
        txn.setStatus("SUCCESS");
        txn.setSourceAccount("ACC1001");

        when(transactionService.withdraw("ACC1001", 500.0))
                .thenReturn(txn);

        mockMvc.perform(post("/api/transactions/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("T2"))
                .andExpect(jsonPath("$.type").value("WITHDRAW"))
                .andExpect(jsonPath("$.amount").value(500.0))
                .andExpect(jsonPath("$.sourceAccount").value("ACC1001"));
    }

    // -------------------------------------------------------
    // TRANSFER
    // -------------------------------------------------------
    @Test
    void testTransfer() throws Exception {
        TransferRequest req = new TransferRequest();
        req.setFromAccount("ACC1001");
        req.setToAccount("ACC2002");
        req.setAmount(300.0);

        Transaction txn = new Transaction();
        txn.setTransactionId("T3");
        txn.setType("TRANSFER");
        txn.setAmount(300.0);
        txn.setTimestamp(Instant.now());
        txn.setStatus("SUCCESS");
        txn.setSourceAccount("ACC1001");
        txn.setDestinationAccount("ACC2002");

        when(transactionService.transfer("ACC1001", "ACC2002", 300.0))
                .thenReturn(txn);

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("T3"))
                .andExpect(jsonPath("$.type").value("TRANSFER"))
                .andExpect(jsonPath("$.amount").value(300.0))
                .andExpect(jsonPath("$.sourceAccount").value("ACC1001"))
                .andExpect(jsonPath("$.destinationAccount").value("ACC2002"));
    }

    // -------------------------------------------------------
    // GET TRANSACTIONS FOR ACCOUNT
    // -------------------------------------------------------
    @Test
    void testGetTransactionsForAccount() throws Exception {

        Transaction t1 = new Transaction();
        t1.setTransactionId("X1");
        t1.setSourceAccount("ACC1001");

        Transaction t2 = new Transaction();
        t2.setTransactionId("X2");
        t2.setDestinationAccount("ACC1001");

        List<Transaction> list = Arrays.asList(t1, t2);

        when(transactionService.getTransactionsForAccount("ACC1001"))
                .thenReturn(list);

        mockMvc.perform(get("/api/transactions/account/ACC1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].transactionId").value("X1"))
                .andExpect(jsonPath("$[1].transactionId").value("X2"));
    }
}