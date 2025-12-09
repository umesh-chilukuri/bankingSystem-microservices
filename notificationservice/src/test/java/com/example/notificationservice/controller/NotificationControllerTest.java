package com.example.notificationservice.controller;




import com.example.notificationservice.controller.NotificationController;
import com.example.notificationservice.dto.NotificationRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ---------------------------------------------------------
    // SEND NOTIFICATION
    // ---------------------------------------------------------
    @Test
    void testSendNotification() throws Exception {

        NotificationRequest req = new NotificationRequest();
        req.setAccountNumber("ACC1001");
        req.setType("DEPOSIT");
        req.setAmount(500.0);
        req.setTransactionId("TXN12345");

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    /*
    // ---------------------------------------------------------
    // INVALID REQUEST BODY (if you have @NotBlank etc.)
    // ---------------------------------------------------------
    @Test
    void testSendNotification_InvalidBody() throws Exception {

        // Empty object → should fail if validation annotations exist
        NotificationRequest req = new NotificationRequest();

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());   // Works only if DTO has @Valid annotations
    }*/
}