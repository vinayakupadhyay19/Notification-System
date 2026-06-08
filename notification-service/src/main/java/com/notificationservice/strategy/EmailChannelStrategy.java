package com.notificationservice.strategy;

import com.common.dto.NotificationEvent;
import com.common.enums.NotificationType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * LLD Pattern: Strategy Pattern (Concrete Implementation)
 * Handles EMAIL channel validation and preparation logic.
 */
@Slf4j
@Component
public class EmailChannelStrategy implements NotificationChannelStrategy {

    @Override
    public NotificationType getSupportedType() {
        return NotificationType.EMAIL;
    }

    @Override
    public boolean validate(NotificationEvent event) {
        if (!StringUtils.hasText(event.getEmail())) {
            log.warn("EMAIL strategy validation failed: email is blank for eventId={}", event.getEventId());
            return false;
        }
        if (!event.getEmail().contains("@")) {
            log.warn("EMAIL strategy validation failed: invalid email for eventId={}", event.getEventId());
            return false;
        }
        return true;
    }

    @Override
    public NotificationEvent prepare(NotificationEvent event) {
        // Set a default subject if none provided
        if (!StringUtils.hasText(event.getSubject())) {
            event.setSubject("Notification from Our Platform");
        }
        // Wrap message in HTML-friendly format (simplified)
        event.setMessage("<p>" + event.getMessage() + "</p>");
        log.debug("Email event prepared: eventId={}", event.getEventId());
        return event;
    }
}
