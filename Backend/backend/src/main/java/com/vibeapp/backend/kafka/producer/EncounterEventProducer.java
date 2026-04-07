package com.vibeapp.backend.kafka.producer;

import com.vibeapp.backend.kafka.event.GpsPingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Encounter Event Producer — Pushes messages to Kafka topics.
 */
@Service
public class EncounterEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(EncounterEventProducer.class);

    // KafkaTemplate is auto-configured by Spring Boot using the
    // settings in application.yaml 
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EncounterEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publish a GPS Ping.
     * 
     * We pass the userId.toString() as the KEY. This instructs Kafka
     * to hash the user ID and guarantee that every ping for the SAME user
     * lands in the SAME partition. This prevents race conditions where an
     * older ping might overwrite a newer ping if processed out of order.
     */
    public void publishGpsPing(GpsPingEvent event) {
        kafkaTemplate.send("gps-pings", event.getUserId().toString(), event)
                     .whenComplete((result, ex) -> {
                         if (ex == null) {
                             logger.info("Published GPS ping for user {}", event.getUserId());
                         } else {
                             logger.error("Failed to publish GPS ping for user {}", event.getUserId(), ex);
                         }
                     });
    }
}
