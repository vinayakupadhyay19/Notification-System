package com.emailservice.service;

import com.common.dto.NotificationEvent;

/**
 * LLD Pattern: Interface + Dependency Inversion
 * Decouples the Kafka consumer from the actual email processing logic.
 */
public interface EmailService {
    void processEmail(NotificationEvent event);
    void processDlq(NotificationEvent event);
}
