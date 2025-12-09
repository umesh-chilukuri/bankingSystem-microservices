package com.example.notificationservice.controller;




import com.example.notificationservice.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @PostMapping("/send")
    public void sendNotification(@RequestBody NotificationRequest request) {

        logger.info("Notification -> account={}, type={}, amount={}, txnId={}",
                request.getAccountNumber(),
                request.getType(),
                request.getAmount(),
                request.getTransactionId());

        // No DB — just simulate sending an email
        logger.info("Email sent to account {} for transaction {}",
                request.getAccountNumber(),
                request.getTransactionId());
    }
}