package com.vibeapp.backend.kafka.consumer;

import com.vibeapp.backend.kafka.event.GpsPingEvent;
import com.vibeapp.backend.metrics.VibeMetrics;
import com.vibeapp.backend.model.Encounter;
import com.vibeapp.backend.repository.EncounterRepository;
import com.vibeapp.backend.service.RevealJobScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

/**
 * EncounterDetectorConsumer — Processes incoming GPS pings.
 * 
 * It belongs to the "encounter-detector" consumer group. All consumers in
 * this group split the partitions of the "gps-pings" topic amongst themselves.
 */
@Service
public class EncounterDetectorConsumer {

    private static final Logger logger = LoggerFactory.getLogger(EncounterDetectorConsumer.class);

    private final EncounterRepository encounterRepository;
    private final RevealJobScheduler revealJobScheduler;
    private final StringRedisTemplate redisTemplate;
    private final VibeMetrics vibeMetrics;

    public EncounterDetectorConsumer(EncounterRepository encounterRepository,
                                     RevealJobScheduler revealJobScheduler,
                                     StringRedisTemplate redisTemplate,
                                     VibeMetrics vibeMetrics) {
        this.encounterRepository = encounterRepository;
        this.revealJobScheduler = revealJobScheduler;
        this.redisTemplate = redisTemplate;
        this.vibeMetrics = vibeMetrics;
    }

    /**
     * Listens to the gps-pings topic. 
     * Jackson automatically unmarshals the JSON back into our GpsPingEvent.
     */
    @KafkaListener(topics = "gps-pings", groupId = "encounter-detector")
    public void handleGpsPing(GpsPingEvent event) {
        logger.info("Processing GPS ping for user {}", event.getUserId());

        // 1. Query PostGIS for nearby users (within 50m)
        List<UUID> nearbyUserIds = encounterRepository.findUserIdsWithin50Metres(
            event.getLat(), event.getLng(), event.getUserId());

        for (UUID nearbyUserId : nearbyUserIds) {
            String deduplicationKey = "enc:" + sortedKey(event.getUserId(), nearbyUserId);

            // 2. Check ultra-fast Redis cache to prevent identical back-to-back pings
            if (Boolean.TRUE.equals(redisTemplate.hasKey(deduplicationKey))) {
                continue; 
            }

            // 3. Fallback to DB check for persistence-level dedup for the day
            if (encounterRepository.existsTodayBetween(event.getUserId(), nearbyUserId)) {
                continue;
            }

            // 4. Create and save new Encounter!
            Encounter enc = new Encounter();
            enc.setUserAId(event.getUserId());
            enc.setUserBId(nearbyUserId);
            enc.setSource("gps");
            // Location approx will be safely generated on DB side or mapped later 
            // for simplicity we'll just omit setting the approx geometry in the object layer for now
            
            enc = encounterRepository.save(enc);
            vibeMetrics.recordEncounterCreated();

            // 5. Store deduction cache in Redis for 24 hours
            redisTemplate.opsForValue().set(deduplicationKey, "1", Duration.ofHours(24));

            // 6. Schedule our Redisson delay queue
            revealJobScheduler.scheduleReveal(enc.getId());

            logger.info("Encounter created between {} and {}, reveals at {}", 
                enc.getUserAId(), enc.getUserBId(), enc.getRevealAt());
        }
    }

    /**
     * Always returns "smaller_larger" string format to ensure bidirectional 
     * encounters map to the exact same Redis key.
     */
    private String sortedKey(UUID a, UUID b) {
        if (a.compareTo(b) < 0) {
            return a.toString() + "_" + b.toString();
        } else {
            return b.toString() + "_" + a.toString();
        }
    }
}
