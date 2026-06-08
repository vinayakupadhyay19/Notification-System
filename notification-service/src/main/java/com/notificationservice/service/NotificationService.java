package com.notificationservice.service;

import com.notificationservice.dto.NotificationRequest;
import com.notificationservice.model.Notification;

import java.util.List;

/**
 * LLD Pattern: Interface + Dependency Inversion Principle (DIP)
 * Higher-level modules (controller) depend on this abstraction, not the concrete class.
 */
public interface NotificationService {
    Notification createAndPublish(NotificationRequest request);
    List<Notification> getNotificationsByUser(Long userId);
    List<Notification> getAllNotifications();
}
