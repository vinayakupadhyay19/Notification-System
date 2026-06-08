package com.emailservice.controller;

import com.common.enums.NotificationStatus;
import com.emailservice.model.EmailDeliveryLog;
import com.emailservice.repository.EmailDeliveryLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * LLD Pattern: Controller (Single Responsibility)
 * Exposes read-only delivery log endpoints for observability.
 */
@RestController
@RequestMapping("/api/email-logs")
@RequiredArgsConstructor
public class EmailDeliveryController {

    private final EmailDeliveryLogRepository repository;

    @GetMapping
    public ResponseEntity<List<EmailDeliveryLog>> getAll() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<EmailDeliveryLog>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(repository.findByUserId(userId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<EmailDeliveryLog>> getByStatus(@PathVariable NotificationStatus status) {
        return ResponseEntity.ok(repository.findByStatus(status));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<EmailDeliveryLog> getByEventId(@PathVariable String eventId) {
        return repository.findByEventId(eventId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
