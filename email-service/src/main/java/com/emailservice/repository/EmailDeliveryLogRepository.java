package com.emailservice.repository;

import com.common.enums.NotificationStatus;
import com.emailservice.model.EmailDeliveryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmailDeliveryLogRepository extends JpaRepository<EmailDeliveryLog, Long> {
    Optional<EmailDeliveryLog> findByEventId(String eventId);
    List<EmailDeliveryLog> findByStatus(NotificationStatus status);
    List<EmailDeliveryLog> findByUserId(Long userId);
}
