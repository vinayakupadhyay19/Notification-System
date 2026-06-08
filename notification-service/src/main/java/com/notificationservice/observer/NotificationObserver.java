package com.notificationservice.observer;

import com.common.dto.NotificationEvent;

/**
 * LLD Pattern: Observer Pattern
 * Any component interested in notification lifecycle events implements this interface.
 * The NotificationPublisher (subject) notifies all observers after publishing.
 *
 * Benefits:
 * - Decouples event publishing from side-effects (logging, audit, metrics)
 * - Easy to add new observers without modifying the publisher
 */
public interface NotificationObserver {
    void onNotificationPublished(NotificationEvent event);
}
