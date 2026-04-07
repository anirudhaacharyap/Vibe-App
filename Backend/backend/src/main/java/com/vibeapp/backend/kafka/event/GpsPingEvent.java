package com.vibeapp.backend.kafka.event;

import java.util.UUID;

/**
 * GpsPingEvent — The payload sent through Kafka when a user pings their location.
 *
 * This simple POJO is what Jackson automatically serializes into JSON
 * before sending it to the "gps-pings" Kafka topic.
 * 
 * Example JSON:
 * {
 *   "userId": "123e4567-e89b-12d3-a456-426614174000",
 *   "lat": 12.9352,
 *   "lng": 77.6245,
 *   "timestamp": 1712210000000
 * }
 */
public class GpsPingEvent {

    private UUID userId;
    private double lat;
    private double lng;
    private long timestamp;

    // Jackson requires a no-args constructor for deserialization
    public GpsPingEvent() {
    }

    public GpsPingEvent(UUID userId, double lat, double lng, long timestamp) {
        this.userId = userId;
        this.lat = lat;
        this.lng = lng;
        this.timestamp = timestamp;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
