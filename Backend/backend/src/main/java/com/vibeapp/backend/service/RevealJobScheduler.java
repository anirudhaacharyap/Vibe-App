package com.vibeapp.backend.service;

import org.redisson.api.RBlockingQueue;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * RevealJobScheduler — Puts encounters into a delayed queue.
 *
 * This service takes a newly created Encounter ID and tells Redis to
 * hold onto it for exactly 4 hours. Once the 4 hours expire, Redis
 * will push the ID into the blocking queue for processing.
 */
@Service
public class RevealJobScheduler {

    private static final Logger logger = LoggerFactory.getLogger(RevealJobScheduler.class);
    
    // We only need the Redisson client
    private final RedissonClient redissonClient;

    public RevealJobScheduler(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    /**
     * Schedule a reveal 4 hours into the future.
     * Uses Redis so the delay survives if the app server restarts!
     */
    public void scheduleReveal(UUID encounterId) {
        // 1. Get the destination queue where expired items go
        RBlockingQueue<String> blockingQueue = redissonClient.getBlockingQueue("encounter-reveals");
        
        // 2. Get the "holding bin" (DelayedQueue) mapped to that exact destination
        RDelayedQueue<String> delayedQueue = redissonClient.getDelayedQueue(blockingQueue);
        
        // 3. Offer the item with the delay.
        delayedQueue.offer(encounterId.toString(), 4, TimeUnit.HOURS);

        logger.info("Scheduled reveal for encounter {} in 4 hours", encounterId);
    }
}
