package com.emailservice.consumer;

import com.common.constants.KafkaTopicConstants;
import com.common.dto.NotificationEvent;
import com.emailservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

/**
 * LLD Pattern: Consumer (Single Responsibility)
 * Only responsibility: listen to Kafka and delegate to EmailService.
 *
 * Fault Tolerance via @RetryableTopic:
 * - attempts = 4 → 1 original + 3 retries
 * - backoff = 2s exponential (2s, 4s, 8s)
 * - After all retries fail → routed to .DLT topic
 *
 * A separate @KafkaListener handles the DLT topic.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailKafkaConsumer {

    private final EmailService emailService;

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 2000, multiplier = 2.0),
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
            dltTopicSuffix = ".DLT",
            autoCreateTopics = "false"
    )
    @KafkaListener(
            topics = KafkaTopicConstants.EMAIL_TOPIC,
            groupId = KafkaTopicConstants.EMAIL_GROUP,
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeEmail(
            @Payload NotificationEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Consumed email event | topic={} | partition={} | offset={} | eventId={}",
                topic, partition, offset, event.getEventId());

        emailService.processEmail(event);
    }

    /**
     * Dead Letter Topic listener — handles permanently failed events.
     * No retries here; just log and persist the terminal DLQ state.
     */
    @KafkaListener(
            topics = KafkaTopicConstants.EMAIL_DLT,
            groupId = KafkaTopicConstants.EMAIL_GROUP + "-dlq",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeDlt(
            @Payload NotificationEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {

        log.error("DLT event received | topic={} | eventId={} | userId={}",
                topic, event.getEventId(), event.getUserId());

        emailService.processDlq(event);
    }
}
