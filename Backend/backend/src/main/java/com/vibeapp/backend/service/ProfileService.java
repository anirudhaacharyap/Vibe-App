package com.vibeapp.backend.service;

import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.UserRepository;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Profile Service — Handles user profile updates.
 *
 * Currently only supports location updates. Will grow to
 * handle bio edits, photo uploads, etc. in future phases.
 */
@Service
public class ProfileService {

    private final UserRepository userRepository;

    /**
     * GeometryFactory creates JTS geometry objects (Point, Polygon, etc).
     *
     * PrecisionModel() — uses double-precision floating point (default).
     * 4326 — the SRID (Spatial Reference ID) for WGS84, the GPS
     *         coordinate system. This matches the columnDefinition
     *         in User.java: geometry(Point,4326).
     *
     * We create it once and reuse it — it's thread-safe and creating
     * one per request would be wasteful.
     */
    private final GeometryFactory geometryFactory =
        new GeometryFactory(new PrecisionModel(), 4326);

    public ProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Update a user's GPS location.
     *
     * @param userId  The UUID of the currently authenticated user
     * @param lat     Latitude  (-90 to +90)
     * @param lng     Longitude (-180 to +180)
     * @return The updated User entity
     *
     * IMPORTANT: JTS Coordinate takes (x, y) = (longitude, latitude)
     * This matches PostGIS convention but is the OPPOSITE of what
     * humans naturally write (lat, lng). Getting this backwards is
     * the #1 bug with spatial code.
     *
     *   ✅ new Coordinate(lng, lat)   → correct
     *   ❌ new Coordinate(lat, lng)   → your point ends up in the
     *      wrong hemisphere or even outside valid bounds
     */
    public User updateLocation(UUID userId, double lat, double lng) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Create a JTS Point: Coordinate(x=longitude, y=latitude)
        Point point = geometryFactory.createPoint(new Coordinate(lng, lat));

        user.setLocation(point);
        return userRepository.save(user);
    }
}
