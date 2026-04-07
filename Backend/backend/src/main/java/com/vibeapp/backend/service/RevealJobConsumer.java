package com.vibeapp.backend.service;

import com.vibeapp.backend.model.Encounter;
import com.vibeapp.backend.repository.EncounterRepository;
import jakarta.annotation.PostConstruct;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * RevealJobConsumer — Reads from Redisson blocking queue after delays expire.
 *
 * It loops infinitely in a separate thread. When an Encounter ID arrives 
 * (meaning it has been exactly 4 hours since creation), it reveals the encounter.
 */
@Service
public class RevealJobConsumer {

    private static final Logger logger = LoggerFactory.getLogger(RevealJobConsumer.class);

    private final RedissonClient redissonClient;
    private final EncounterRepository encounterRepository;

    public RevealJobConsumer(RedissonClient redissonClient, EncounterRepository encounterRepository) {
        this.redissonClient = redissonClient;
        this.encounterRepository = encounterRepository;
    }

    /**
     * @PostConstruct runs ONCE when the Spring application starts up.
     * We start a new long-running thread so it doesn't block the rest
     * of the app from starting.
     */
    @PostConstruct
    public void startConsuming() {
        new Thread(() -> {
            RBlockingQueue<String> queue = redissonClient.getBlockingQueue("encounter-reveals");
            // Infinite loop listening to Redis
            while (true) {
                try {
                    // .take() blocks (waits) until an item is available.
                    // When the 4 hours expire for an ID, Redis pushes it here.
                    String encounterId = queue.take();
                    processReveal(UUID.fromString(encounterId));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.error("RevealJobConsumer interrupted", e);
                    break;
                } catch (Exception e) {
                    logger.error("Error processing reveal", e);
                }
            }
        }).start();
    }

    @Transactional
    public void processReveal(UUID encounterId) {
        Encounter encounter = encounterRepository.findById(encounterId).orElse(null);
        
        if (encounter == null || encounter.isRevealed()) {
            return; // Skip if deleted or already processed
        }

        // Reveal it
        encounter.setRevealed(true);
        encounterRepository.save(encounter);

        logger.info("Revealed encounter {} between {} and {}", 
                encounterId, encounter.getUserAId(), encounter.getUserBId());

        logger.info("Would notify users via FCM here — FCM setup coming in a later step");
    }
}
