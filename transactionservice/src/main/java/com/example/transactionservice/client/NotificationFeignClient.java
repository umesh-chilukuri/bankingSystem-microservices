package com.example.transactionservice.client;

import com.example.transactionservice.config.FeignConfig;
import com.example.transactionservice.dto.NotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "notification-service",configuration = FeignConfig.class)
public interface NotificationFeignClient {

    @PostMapping("/api/notifications/send")
    void sendNotification(NotificationRequest request);
}
