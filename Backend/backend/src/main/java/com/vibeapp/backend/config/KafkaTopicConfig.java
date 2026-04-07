package com.vibeapp.backend.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * KafkaTopicConfig — Creates Kafka topics automatically on startup.
 *
 * Kafka needs to know which topics exist so it can accept messages.
 * In production, you might create topics manually with scripts,
 * but creating them via Spring Beans ensures they exist for dev/test.
 *
 * WHAT ARE PARTITIONS?
 * Kafka splits topics into "partitions" (parallel lanes).
 * If you have 3 partitions and 3 instances of your app reading from
 * the same consumer group, Kafka assigns 1 partition to each instance.
 *
 * When publishing, messages with the SAME KEY (e.g. userId) always
 * go to the SAME PARTITION. This guarantees all events for a specific
 * user are processed IN ORDER.
 */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic gpsPingsTopic() {
        // "gps-pings" will be a high traffic topic, so we give it 3 partitions
        // to allow up to 3 consumer instances to process it in parallel.
        return TopicBuilder.name("gps-pings")
                .partitions(3)
                .replicas(1) // 1 replica because we only have 1 Kafka broker in Docker
                .build();
    }

    @Bean
    public NewTopic bleEncountersTopic() {
        return TopicBuilder.name("ble-encounters")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic musicRefreshTopic() {
        return TopicBuilder.name("music-refresh")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
