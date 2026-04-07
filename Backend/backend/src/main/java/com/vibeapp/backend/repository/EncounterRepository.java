package com.vibeapp.backend.repository;

import com.vibeapp.backend.model.Encounter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Encounter Repository — Queries for tracking users crossing paths.
 */
@Repository
public interface EncounterRepository extends JpaRepository<Encounter, UUID> {

    /**
     * 1. Find users within 50 metres using PostGIS.
     * Uses ST_DWithin to rapidly filter points on the Earth's geoid (geography).
     * 
     * IMPORTANT: ST_MakePoint takes (longitude, latitude), NOT (latitude, longitude).
     */
    @Query(value = """
        SELECT u.id FROM users u
        WHERE u.location IS NOT NULL
        AND u.id != :currentUserId
        AND ST_DWithin(
            u.location::geography,
            ST_MakePoint(:lng, :lat)::geography,
            50
        )
        """, nativeQuery = true)
    List<UUID> findUserIdsWithin50Metres(
        @Param("lat") double lat,
        @Param("lng") double lng,
        @Param("currentUserId") UUID currentUserId
    );

    /**
     * 2. Check if encounter already exists between two users today.
     * Prevents duplicate encounters from spamming users sitting in the same office.
     */
    @Query(value = """
        SELECT COUNT(*) > 0 FROM encounters e
        WHERE ((e.user_a_id = :a AND e.user_b_id = :b)
            OR (e.user_a_id = :b AND e.user_b_id = :a))
        AND DATE(e.encountered_at) = CURRENT_DATE
        """, nativeQuery = true)
    boolean existsTodayBetween(
        @Param("a") UUID a,
        @Param("b") UUID b
    );

    /**
     * 3. Find revealed encounters for a user.
     * REST endpoints call this to list "Crossed Paths".
     */
    @Query(value = """
        SELECT e.* FROM encounters e
        WHERE (e.user_a_id = :userId
            OR e.user_b_id = :userId)
        AND e.revealed = true
        ORDER BY e.encountered_at DESC
        """, nativeQuery = true)
    List<Encounter> findRevealedForUser(
        @Param("userId") UUID userId
    );
}
