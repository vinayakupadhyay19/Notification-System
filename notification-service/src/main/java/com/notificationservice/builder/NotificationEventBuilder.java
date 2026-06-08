package com.notificationservice.builder;

import com.common.dto.NotificationEvent;
import com.common.enums.NotificationStatus;
import com.notificationservice.dto.NotificationRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * LLD Pattern: Builder Pattern (Dedicated Builder Class)
 * Encapsulates the complex construction logic of NotificationEvent.
 * The @Component makes it Spring-managed so it can be injected wherever needed.
 *
 * Benefits:
 * - Centralizes object construction rules
 * - Avoids telescoping constructors
 * - Easy to extend with new fields without breaking callers
 */
@Component
public class NotificationEventBuilder {

    /**
     * Builds a fresh NotificationEvent from an incoming API request.
     * Sets PENDING status and generates a UUID event ID automatically.
     */
    public NotificationEvent buildFromRequest(NotificationRequest request) {
        return NotificationEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .userId(request.getUserId())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .subject(request.getSubject())
                .message(request.getMessage())
                .type(request.getType())
                .status(NotificationStatus.PENDING)
                .timestamp(LocalDateTime.now())
                .retryCount(0)
                .build();
    }
}
