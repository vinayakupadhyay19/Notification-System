package com.notificationservice.repository;

import com.common.enums.NotificationStatus;
import com.notificationservice.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Optional<Notification> findByEventId(String eventId);
    List<Notification> findByStatus(NotificationStatus status);
    List<Notification> findByUserId(Long userId);
}
