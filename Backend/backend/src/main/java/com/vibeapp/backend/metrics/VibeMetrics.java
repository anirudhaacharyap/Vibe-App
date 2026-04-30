package com.vibeapp.backend.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * VibeMetrics — Central registry of custom business metrics.
 * ============================================================
 *
 * HOW MICROMETER WORKS:
 * Micrometer is a "metrics façade" — like SLF4J for logging,
 * but for metrics. You write metrics code ONCE using Micrometer's
 * API, and it translates to whatever backend you use (Prometheus,
 * Datadog, CloudWatch, etc.).
 *
 * Spring Boot auto-configures a MeterRegistry bean. We inject
 * it and register our custom metrics in @PostConstruct.
 *
 * METRIC TYPES:
 *   Counter — a value that only goes UP (total GPS pings ever)
 *   Timer   — measures duration AND count (feed generation time)
 *   Gauge   — a value that goes UP and DOWN (current queue size)
 *
 * NAMING CONVENTION:
 *   "vibe.gps.pings.received" → Prometheus auto-converts dots
 *   to underscores: "vibe_gps_pings_received_total"
 *   The "_total" suffix is added automatically for counters.
 */
@Component
public class VibeMetrics {

    private final MeterRegistry meterRegistry;

    // ─── Counters (increment on each event) ─────────────────
    private Counter gpsPingsReceived;
    private Counter encountersCreated;
    private Counter matchesCreated;
    private Counter fcmSentSuccess;
    private Counter fcmSentFailed;
    private Counter swipesLike;
    private Counter swipesPass;
    private Counter eventRoomsCreated;

    // ─── Timers (measure duration + count) ──────────────────
    private Timer feedGenerationTime;
    private Timer grpcVectorizeTime;
    private Timer grpcBatchScoreTime;
    private Timer postGisProximityQueryTime;

    public VibeMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    /**
     * Register all custom metrics on startup.
     *
     * WHY @PostConstruct?
     * Spring creates the VibeMetrics bean and injects MeterRegistry.
     * THEN @PostConstruct runs — at this point the registry is ready
     * to accept metric registrations. If we did this in the constructor,
     * the registry might not be fully initialized yet.
     */
    @PostConstruct
    public void init() {
        // Counters
        gpsPingsReceived = Counter.builder("vibe.gps.pings.received")
                .description("Total GPS pings received from mobile devices")
                .register(meterRegistry);

        encountersCreated = Counter.builder("vibe.encounters.created")
                .description("Total encounters created by proximity detection")
                .tag("source", "gps")
                .register(meterRegistry);

        matchesCreated = Counter.builder("vibe.matches.created")
                .description("Total mutual matches created")
                .register(meterRegistry);

        swipesLike = Counter.builder("vibe.swipes")
                .description("Total like swipes")
                .tag("direction", "like")
                .register(meterRegistry);

        swipesPass = Counter.builder("vibe.swipes")
                .description("Total pass swipes")
                .tag("direction", "pass")
                .register(meterRegistry);

        fcmSentSuccess = Counter.builder("vibe.fcm.sent")
                .description("Total FCM notifications sent successfully")
                .tag("result", "success")
                .register(meterRegistry);

        fcmSentFailed = Counter.builder("vibe.fcm.sent")
                .description("Total FCM notifications that failed")
                .tag("result", "failed")
                .register(meterRegistry);

        eventRoomsCreated = Counter.builder("vibe.event.rooms.created")
                .description("Total event rooms created by DBSCAN detection")
                .register(meterRegistry);

        // Timers
        feedGenerationTime = Timer.builder("vibe.feed.generation.time")
                .description("Time to generate the swipe feed")
                .register(meterRegistry);

        grpcVectorizeTime = Timer.builder("vibe.grpc.vectorize.time")
                .description("gRPC Vectorize call duration")
                .register(meterRegistry);

        grpcBatchScoreTime = Timer.builder("vibe.grpc.batch.score.time")
                .description("gRPC BatchScore call duration")
                .register(meterRegistry);

        postGisProximityQueryTime = Timer.builder("vibe.postgis.proximity.query.time")
                .description("PostGIS ST_DWithin proximity query duration")
                .register(meterRegistry);
    }

    // ─── Counter Methods ────────────────────────────────────

    public void recordGpsPing() {
        gpsPingsReceived.increment();
    }

    public void recordEncounterCreated() {
        encountersCreated.increment();
    }

    public void recordMatch() {
        matchesCreated.increment();
    }

    public void recordSwipeLike() {
        swipesLike.increment();
    }

    public void recordSwipePass() {
        swipesPass.increment();
    }

    public void recordFcmSuccess() {
        fcmSentSuccess.increment();
    }

    public void recordFcmFailed() {
        fcmSentFailed.increment();
    }

    public void recordEventRoomCreated() {
        eventRoomsCreated.increment();
    }

    // ─── Timer Methods ──────────────────────────────────────

    public void recordFeedGeneration(long durationMs) {
        feedGenerationTime.record(durationMs, TimeUnit.MILLISECONDS);
    }

    public void recordGrpcVectorize(long durationMs) {
        grpcVectorizeTime.record(durationMs, TimeUnit.MILLISECONDS);
    }

    public void recordGrpcBatchScore(long durationMs) {
        grpcBatchScoreTime.record(durationMs, TimeUnit.MILLISECONDS);
    }

    public void recordPostGisQuery(long durationMs) {
        postGisProximityQueryTime.record(durationMs, TimeUnit.MILLISECONDS);
    }
}
