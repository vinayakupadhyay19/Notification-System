package com.notificationservice.config;

import com.common.constants.KafkaTopicConstants;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * LLD Pattern: Configuration Object Pattern
 * Declarative topic creation — Spring's KafkaAdmin picks these up automatically.
 */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic notificationTopic() {
        return TopicBuilder.name(KafkaTopicConstants.NOTIFICATION_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic notificationDlt() {
        return TopicBuilder.name(KafkaTopicConstants.NOTIFICATION_DLT)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic emailTopic() {
        return TopicBuilder.name(KafkaTopicConstants.EMAIL_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
