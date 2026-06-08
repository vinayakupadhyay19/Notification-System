package com.common.dto;

import com.common.enums.NotificationStatus;
import com.common.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * LLD Pattern: Builder Pattern + DTO
 * Immutable data transfer object shared across microservices via common-lib.
 * Builder pattern enables readable, flexible object construction.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent implements Serializable {

    private String eventId;          // Unique event identifier (UUID)
    private Long userId;             // User who triggered the notification
    private String email;            // Recipient email address
    private String phoneNumber;      // Recipient phone (for SMS)
    private String message;          // Notification content
    private String subject;          // Email subject line
    private NotificationType type;   // EMAIL / SMS / PUSH
    private NotificationStatus status; // PENDING / SENT / FAILED / DLQ
    private LocalDateTime timestamp; // Event creation time
    private int retryCount;          // How many times delivery was retried
}
