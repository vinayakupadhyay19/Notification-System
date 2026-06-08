package com.notificationservice.kafka;

import com.common.constants.KafkaTopicConstants;
import com.common.dto.NotificationEvent;
import com.notificationservice.observer.NotificationObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * LLD Pattern: Publisher (Subject) in Observer Pattern + Single Responsibility
 * Publishes NotificationEvent to Kafka and notifies all registered observers.
 *
 * Responsibilities:
 * 1. Send event to correct Kafka topic based on type
 * 2. Notify all observers on successful publish
 * 3. Handle async send results (success/failure callbacks)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationKafkaProducer {

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;
    private final List<NotificationObserver> observers; // All Observer beans auto-injected

    /**
     * Publishes a NotificationEvent to the appropriate Kafka topic.
     * Uses eventId as message key to ensure same-user events go to same partition.
     */
    public void publish(NotificationEvent event) {
        String topic = resolveTopic(event);

        CompletableFuture<SendResult<String, NotificationEvent>> future =
                kafkaTemplate.send(topic, event.getEventId(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Event published successfully | topic={} | eventId={} | partition={} | offset={}",
                        topic,
                        event.getEventId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
                // Observer Pattern: notify all observers
                notifyObservers(event);
            } else {
                log.error("Failed to publish event | eventId={} | error={}", event.getEventId(), ex.getMessage());
            }
        });
    }

    /**
     * Resolves the target Kafka topic by notification type.
     * Extensible: add new types here as needed.
     */
    private String resolveTopic(NotificationEvent event) {
        return switch (event.getType()) {
            case EMAIL -> KafkaTopicConstants.EMAIL_TOPIC;
            case SMS, PUSH -> KafkaTopicConstants.NOTIFICATION_TOPIC;
        };
    }

    private void notifyObservers(NotificationEvent event) {
        observers.forEach(observer -> {
            try {
                observer.onNotificationPublished(event);
            } catch (Exception e) {
                log.warn("Observer {} threw exception: {}", observer.getClass().getSimpleName(), e.getMessage());
            }
        });
    }
}
