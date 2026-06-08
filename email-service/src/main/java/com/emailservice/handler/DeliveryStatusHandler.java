package com.emailservice.handler;

import com.common.dto.NotificationEvent;
import com.common.enums.NotificationStatus;
import com.emailservice.model.EmailDeliveryLog;
import com.emailservice.repository.EmailDeliveryLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * LLD Pattern: Template Method Pattern
 * Defines the skeleton for handling a delivery outcome (success or failure).
 * Also: Single Responsibility — only handles status persistence.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryStatusHandler {

    private final EmailDeliveryLogRepository repository;

    public EmailDeliveryLog markSent(NotificationEvent event) {
        return persist(event, NotificationStatus.SENT, null);
    }

    public EmailDeliveryLog markFailed(NotificationEvent event, String errorMessage) {
        return persist(event, NotificationStatus.FAILED, errorMessage);
    }

    public EmailDeliveryLog markDlq(NotificationEvent event, String errorMessage) {
        return persist(event, NotificationStatus.DLQ, errorMessage);
    }

    private EmailDeliveryLog persist(NotificationEvent event, NotificationStatus status, String error) {
        EmailDeliveryLog deliveryLog = repository.findByEventId(event.getEventId())
                .orElseGet(() -> EmailDeliveryLog.builder()
                        .eventId(event.getEventId())
                        .userId(event.getUserId())
                        .recipientEmail(event.getEmail())
                        .subject(event.getSubject())
                        .message(event.getMessage())
                        .build());

        deliveryLog.setStatus(status);
        deliveryLog.setErrorMessage(error);
        deliveryLog.setRetryCount(event.getRetryCount());

        EmailDeliveryLog saved = repository.save(deliveryLog);
        log.info("Delivery status updated | eventId={} | status={}", event.getEventId(), status);
        return saved;
    }
}
