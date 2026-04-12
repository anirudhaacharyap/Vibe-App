package com.vibeapp.backend.scheduler;

import com.vibeapp.backend.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * EventRoomCleanupScheduler — Deactivates expired event rooms every 5 minutes.
 *
 * This is a safety net that runs independently of the EventDetectorConsumer.
 * Even if no new GPS pings arrive, expired rooms still get cleaned up.
 */
@Component
public class EventRoomCleanupScheduler {

    private static final Logger logger = LoggerFactory.getLogger(EventRoomCleanupScheduler.class);

    private final EventService eventService;

    public EventRoomCleanupScheduler(EventService eventService) {
        this.eventService = eventService;
    }

    @Scheduled(fixedDelay = 300000) // Every 5 minutes
    public void cleanupExpiredRooms() {
        eventService.expireOldRooms();
        logger.info("Event room cleanup ran");
    }
}
