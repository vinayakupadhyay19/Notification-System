package com.common.constants;

/**
 * LLD Pattern: Constants Class (Single Source of Truth)
 * Centralizes all Kafka topic names to prevent magic strings across services.
 */
public final class KafkaTopicConstants {

    private KafkaTopicConstants() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static final String NOTIFICATION_TOPIC  = "notification-topic";
    public static final String EMAIL_TOPIC         = "email-topic";
    public static final String NOTIFICATION_DLT    = "notification-topic.DLT";
    public static final String EMAIL_DLT           = "email-topic.DLT";

    public static final String NOTIFICATION_GROUP  = "notification-consumer-group";
    public static final String EMAIL_GROUP         = "email-consumer-group";
}
