package com.vibeapp.backend.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RedissonConfig — Configures the Redisson client.
 *
 * WHAT IS REDISSON?
 * Redisson is a sophisticated Redis client for Java. While Spring Data
 * Redis gives you simple get/set operations via RedisTemplate, Redisson
 * provides distributed Java data structures built on top of Redis.
 *
 * For our feature, we are using Redisson's RDelayedQueue.
 * It allows us to schedule an ID like "encounter-123" to appear in a queue
 * exactly 4 hours from now, completely replacing the need for a separate
 * job scheduler (like Quartz or Postgres cron tables) while surviving server
 * reboots.
 */
@Configuration
public class RedissonConfig {

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        // Since we are using Docker compose for local dev, our redis
        // is available at localhost:6379 for the host machine.
        config.useSingleServer()
                .setAddress("redis://localhost:6379");
        return Redisson.create(config);
    }
}
