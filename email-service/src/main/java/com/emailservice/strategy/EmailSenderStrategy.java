package com.emailservice.strategy;

import com.common.dto.NotificationEvent;

/**
 * LLD Pattern: Strategy Pattern
 * Abstracts the email sending mechanism.
 * Concrete implementations: SmtpEmailSender, MockEmailSender (for tests), etc.
 *
 * Benefits:
 * - Swap email providers without touching business logic
 * - Easily mockable in unit tests
 */
public interface EmailSenderStrategy {

    /**
     * Sends an email based on the notification event.
     * @throws EmailSendException if sending fails after retries
     */
    void send(NotificationEvent event);

    /**
     * Returns a human-readable name for this sender (for logging).
     */
    String getSenderName();
}
