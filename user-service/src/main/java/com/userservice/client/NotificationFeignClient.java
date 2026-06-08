package com.userservice.client;

import com.userservice.dto.NotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * LLD Pattern: Proxy / Facade Pattern via Feign Client
 * Abstracts HTTP call to notification-service behind a clean interface.
 * The caller has no idea about the underlying HTTP transport.
 */
@FeignClient(name = "notification-service", url = "${notification.service.url:http://localhost:8081}")
public interface NotificationFeignClient {

    @PostMapping("/api/notifications")
    void sendNotification(@RequestBody NotificationRequest request);
}
