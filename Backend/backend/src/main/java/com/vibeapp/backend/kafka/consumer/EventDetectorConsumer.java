package com.vibeapp.backend.kafka.consumer;

import com.vibeapp.backend.kafka.event.GpsPingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * EventDetectorConsumer — Gathers data for DBSCAN clustering.
 *
 * It uses the EXACT SAME topics as the EncounterDetectorConsumer!
 * Why? Because Kafka is a publish-subscribe log. Multiple consumer groups
 * read the same data at the same time, without stealing messages from each other.
 * 
 *   - "encounter-detector" finds two users passing by.
 *   - "event-detector" buffers data to detect large crowds.
 */
@Service
public class EventDetectorConsumer {

    private static final Logger logger = LoggerFactory.getLogger(EventDetectorConsumer.class);

    // Stub buffer simulating gathering batch data for FastAPI gRPC
    private final CopyOnWriteArrayList<GpsPingEvent> pingBuffer = new CopyOnWriteArrayList<>();

    @KafkaListener(topics = "gps-pings", groupId = "event-detector")
    public void handleGpsPing(GpsPingEvent event) {
        pingBuffer.add(event);
        logger.info("Event detector received ping from user {}, buffer size: {}", 
                     event.getUserId(), pingBuffer.size());
    }
}
