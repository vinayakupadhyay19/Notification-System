package com.notificationservice.strategy;

import com.common.dto.NotificationEvent;
import com.common.enums.NotificationType;

/**
 * LLD Pattern: Strategy Pattern
 * Defines the contract for all notification channel strategies.
 * Each concrete strategy handles a specific delivery channel (Email, SMS, Push).
 *
 * Benefits:
 * - Open/Closed Principle: add new channels without touching existing code
 * - Each channel is independently testable
 * - Runtime selection via Factory
 */
public interface NotificationChannelStrategy {

    /**
     * Returns the notification type this strategy handles.
     */
    NotificationType getSupportedType();

    /**
     * Validates if the event has required fields for this channel.
     */
    boolean validate(NotificationEvent event);

    /**
     * Prepares/enriches the event before publishing to Kafka.
     * E.g., format message, set default subject, etc.
     */
    NotificationEvent prepare(NotificationEvent event);
}
