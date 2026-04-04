package com.vibeapp.backend.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO for updating a user's GPS location.
 *
 * The mobile app sends the user's current coordinates
 * (from the phone's GPS) to the server whenever the user
 * opens the app or moves significantly.
 *
 * Latitude:  -90  to +90  (north/south from equator)
 * Longitude: -180 to +180 (east/west from prime meridian)
 */
public class UpdateLocationRequest {

    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    // --- Getters and Setters ---

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}
