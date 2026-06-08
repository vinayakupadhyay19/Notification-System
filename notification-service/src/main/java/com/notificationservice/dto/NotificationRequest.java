package com.notificationservice.dto;

import com.common.enums.NotificationType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * LLD Pattern: DTO with Bean Validation
 * Validates incoming API payload before entering the business layer.
 */
@Data
public class NotificationRequest {

    @NotNull(message = "UserId is required")
    private Long userId;

    @Email(message = "Valid email is required")
    private String email;

    private String phoneNumber;

    @NotBlank(message = "Message is required")
    private String message;

    private String subject;

    @NotNull(message = "Notification type is required")
    private NotificationType type;
}
