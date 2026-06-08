package com.notificationservice.observer;

import com.common.dto.NotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * LLD Pattern: Observer Pattern (Concrete Observer)
 * Logs an audit trail every time a notification is published.
 */
@Slf4j
@Component
public class AuditLogObserver implements NotificationObserver {

    @Override
    public void onNotificationPublished(NotificationEvent event) {
        log.info("[AUDIT] Notification published | eventId={} | userId={} | type={} | status={} | timestamp={}",
                event.getEventId(),
                event.getUserId(),
                event.getType(),
                event.getStatus(),
                event.getTimestamp());
    }
}
