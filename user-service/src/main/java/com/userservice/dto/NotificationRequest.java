package com.userservice.dto;

import com.common.enums.NotificationType;
import lombok.Builder;
import lombok.Data;

/**
 * LLD Pattern: DTO (Builder)
 * Payload sent from User Service to Notification Service via Feign.
 */
@Data
@Builder
public class NotificationRequest {
    private Long userId;
    private String email;
    private String phoneNumber;
    private String subject;
    private String message;
    private NotificationType type;
}
