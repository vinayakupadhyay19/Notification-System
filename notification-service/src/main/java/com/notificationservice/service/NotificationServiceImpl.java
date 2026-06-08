package com.notificationservice.service;

import com.common.dto.NotificationEvent;
import com.common.enums.NotificationStatus;
import com.notificationservice.builder.NotificationEventBuilder;
import com.notificationservice.dto.NotificationRequest;
import com.notificationservice.factory.NotificationChannelFactory;
import com.notificationservice.kafka.NotificationKafkaProducer;
import com.notificationservice.model.Notification;
import com.notificationservice.repository.NotificationRepository;
import com.notificationservice.strategy.NotificationChannelStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * LLD Pattern: Service Orchestrator
 * Coordinates Builder → Factory → Strategy → Kafka Producer pipeline.
 *
 * Design patterns used:
 * 1. Builder   — NotificationEventBuilder constructs the event
 * 2. Factory   — NotificationChannelFactory resolves the right strategy
 * 3. Strategy  — Validates and prepares the event per channel type
 * 4. Observer  — KafkaProducer notifies observers after publish
 * 5. Template  — Persist → Validate → Prepare → Publish lifecycle
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationEventBuilder eventBuilder;
    private final NotificationChannelFactory channelFactory;
    private final NotificationKafkaProducer kafkaProducer;

    @Override
    @Transactional
    public Notification createAndPublish(NotificationRequest request) {
        log.info("Creating notification for userId={}, type={}", request.getUserId(), request.getType());

        // Step 1: Build event using Builder Pattern
        NotificationEvent event = eventBuilder.buildFromRequest(request);

        // Step 2: Resolve strategy using Factory Pattern
        NotificationChannelStrategy strategy = channelFactory.getStrategy(request.getType());

        // Step 3: Validate using Strategy Pattern
        if (!strategy.validate(event)) {
            throw new IllegalArgumentException(
                    "Validation failed for " + request.getType() + " notification: missing required fields");
        }

        // Step 4: Prepare/enrich event using Strategy Pattern
        event = strategy.prepare(event);

        // Step 5: Persist with PENDING status
        Notification notification = persistNotification(event);
        log.info("Notification persisted with id={}, eventId={}", notification.getId(), event.getEventId());

        // Step 6: Publish to Kafka (async) + notifies Observers
        kafkaProducer.publish(event);

        return notification;
    }

    @Override
    public List<Notification> getNotificationsByUser(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    @Override
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    private Notification persistNotification(NotificationEvent event) {
        Notification notification = Notification.builder()
                .eventId(event.getEventId())
                .userId(event.getUserId())
                .email(event.getEmail())
                .phoneNumber(event.getPhoneNumber())
                .message(event.getMessage())
                .subject(event.getSubject())
                .type(event.getType())
                .status(NotificationStatus.PENDING)
                .timestamp(event.getTimestamp())
                .retryCount(0)
                .build();
        return notificationRepository.save(notification);
    }
}
