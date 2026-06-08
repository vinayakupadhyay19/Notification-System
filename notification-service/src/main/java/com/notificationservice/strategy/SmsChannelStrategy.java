package com.notificationservice.strategy;

import com.common.dto.NotificationEvent;
import com.common.enums.NotificationType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * LLD Pattern: Strategy Pattern (Concrete Implementation)
 * Handles SMS channel validation and preparation logic.
 */
@Slf4j
@Component
public class SmsChannelStrategy implements NotificationChannelStrategy {

    private static final int SMS_MAX_LENGTH = 160;

    @Override
    public NotificationType getSupportedType() {
        return NotificationType.SMS;
    }

    @Override
    public boolean validate(NotificationEvent event) {
        if (!StringUtils.hasText(event.getPhoneNumber())) {
            log.warn("SMS strategy validation failed: phone number blank for eventId={}", event.getEventId());
            return false;
        }
        return true;
    }

    @Override
    public NotificationEvent prepare(NotificationEvent event) {
        // Truncate message to SMS limit
        String message = event.getMessage();
        if (message != null && message.length() > SMS_MAX_LENGTH) {
            event.setMessage(message.substring(0, SMS_MAX_LENGTH - 3) + "...");
            log.debug("SMS message truncated to {} chars for eventId={}", SMS_MAX_LENGTH, event.getEventId());
        }
        return event;
    }
}
