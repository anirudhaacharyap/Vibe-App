package com.vibeapp.backend.controller;

import com.vibeapp.backend.dto.GpsPingRequest;
import com.vibeapp.backend.kafka.event.GpsPingEvent;
import com.vibeapp.backend.kafka.producer.EncounterEventProducer;
import com.vibeapp.backend.metrics.VibeMetrics;
import com.vibeapp.backend.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * EncounterController — Receives background GPS pings from devices.
 */
@RestController
@RequestMapping("/api/encounters")
public class EncounterController {

    private final EncounterEventProducer eventProducer;
    private final VibeMetrics vibeMetrics;

    public EncounterController(EncounterEventProducer eventProducer,
                               VibeMetrics vibeMetrics) {
        this.eventProducer = eventProducer;
        this.vibeMetrics = vibeMetrics;
    }

    /**
     * Submit a background GPS ping.
     * 
     * IMPORTANT: Note that this endpoint returns `ResponseEntity.accepted()`
     * instead of `ok()`. Why? Because 202 Accepted means "I received your
     * request and placed it in a queue, but I haven't processed it yet."
     * 
     * Since processing distances for 1,000 users nearby takes DB cycles,
     * Kafka allows this REST endpoint to answer the phone in <50ms so
     * it doesn't drain the device battery or cause HTTP timeouts.
     */
    @PostMapping("/ping")
    public ResponseEntity<Void> submitPing(@RequestBody GpsPingRequest request) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        GpsPingEvent event = new GpsPingEvent(
                currentUser.getId(),
                request.getLatitude(),
                request.getLongitude(),
                System.currentTimeMillis()
        );

        eventProducer.publishGpsPing(event);
        vibeMetrics.recordGpsPing();

        return ResponseEntity.accepted().build();
    }
}
