package com.vibeapp.backend.kafka.consumer;

import com.vibeapp.backend.grpc.EventGrpcClient;
import com.vibeapp.backend.kafka.event.GpsPingEvent;
import com.vibeapp.backend.service.EventService;
import com.vibeapp.grpc.DetectClusterResponse;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * EventDetectorConsumer — Buffers GPS pings and periodically checks
 * for crowd clusters using DBSCAN via gRPC.
 *
 * HOW IT WORKS:
 *   1. Every GPS ping from every user lands here via Kafka
 *   2. Pings are buffered in a thread-safe list
 *   3. Every 10 minutes, the buffer is drained and sent to Python's
 *      DBSCAN algorithm via gRPC
 *   4. If DBSCAN detects 15+ users within ~200m → Event Mode activates
 *
 * WHY 10 MINUTES?
 * Events don't form instantly. A 10-minute window gives enough time
 * for a crowd to accumulate without creating false positives from
 * brief clusters (e.g., a traffic light where people stop momentarily).
 */
@Service
public class EventDetectorConsumer {

    private static final Logger logger = LoggerFactory.getLogger(EventDetectorConsumer.class);

    private final CopyOnWriteArrayList<GpsPingEvent> pingBuffer = new CopyOnWriteArrayList<>();
    private ScheduledExecutorService scheduler;

    private final EventGrpcClient eventGrpcClient;
    private final EventService eventService;

    public EventDetectorConsumer(EventGrpcClient eventGrpcClient,
                                  EventService eventService) {
        this.eventGrpcClient = eventGrpcClient;
        this.eventService = eventService;
    }

    @PostConstruct
    public void init() {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(
                this::checkForEventCluster,
                0, 10, TimeUnit.MINUTES);
        logger.info("Event detector scheduler started (10-minute interval)");
    }

    @KafkaListener(topics = "gps-pings", groupId = "event-detector")
    public void handleGpsPing(GpsPingEvent event) {
        pingBuffer.add(event);
        logger.info("Event detector buffer size: {}", pingBuffer.size());
    }

    /**
     * Drains the ping buffer and sends all coordinates to Python DBSCAN.
     * If a cluster is detected with 15+ users, creates an Event Room.
     */
    void checkForEventCluster() {
        logger.info("Checking for event cluster, buffer: {} pings", pingBuffer.size());

        if (pingBuffer.isEmpty()) return;

        // Drain buffer atomically
        List<GpsPingEvent> pings = new ArrayList<>(pingBuffer);
        pingBuffer.clear();

        try {
            // Call FastAPI DetectCluster via gRPC
            DetectClusterResponse result = eventGrpcClient.detectCluster(pings);

            logger.info("DBSCAN result: isEvent={}, userCount={}",
                    result.getIsEvent(), result.getUserCount());

            if (result.getIsEvent() && result.getUserCount() >= 15) {
                // Filter pings to only those within 300m of the cluster center
                List<UUID> clusterUserIds = pings.stream()
                        .filter(p -> isWithin300m(p, result))
                        .map(GpsPingEvent::getUserId)
                        .distinct()
                        .collect(Collectors.toList());

                eventService.createOrRefreshEventRoom(
                        result.getCenterLat(),
                        result.getCenterLng(),
                        result.getUserCount(),
                        clusterUserIds
                );
            }
        } catch (Exception e) {
            logger.error("DetectCluster gRPC call failed: {}", e.getMessage());
        }

        // Also clean up expired rooms
        eventService.expireOldRooms();
    }

    /**
     * Approximate distance check — is the ping within 300m of the cluster center?
     *
     * This is a simplified flat-earth approximation:
     *   1 degree latitude ≈ 111,000 metres
     *   We compute: sqrt(dlat² + dlng²) * 111000
     *
     * For distances under 1km at most latitudes, the error is negligible.
     * True Haversine would be more accurate but overkill for 300m precision.
     */
    private boolean isWithin300m(GpsPingEvent ping, DetectClusterResponse result) {
        double latDiff = ping.getLat() - result.getCenterLat();
        double lngDiff = ping.getLng() - result.getCenterLng();
        double approxMetres = Math.sqrt(latDiff * latDiff + lngDiff * lngDiff) * 111000;
        return approxMetres <= 300;
    }
}
