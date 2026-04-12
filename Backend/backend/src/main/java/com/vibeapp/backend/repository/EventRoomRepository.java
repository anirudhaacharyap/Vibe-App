package com.vibeapp.backend.repository;

import com.vibeapp.backend.model.EventRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventRoomRepository extends JpaRepository<EventRoom, UUID> {

    /**
     * Find an active event room within 300 metres of the given location.
     * Uses PostGIS ST_DWithin for geographic distance calculation.
     */
    @Query(value = """
        SELECT e.* FROM event_rooms e
        WHERE e.active = true
        AND e.expires_at > NOW()
        AND ST_DWithin(
            e.center::geography,
            ST_MakePoint(:lng, :lat)::geography,
            300
        )
        ORDER BY e.created_at DESC
        LIMIT 1
        """, nativeQuery = true)
    Optional<EventRoom> findActiveNearLocation(
        @Param("lat") double lat,
        @Param("lng") double lng);

    /**
     * Find all active rooms that have passed their expiry time.
     * Used by the cleanup scheduler to deactivate stale rooms.
     */
    @Query("SELECT e FROM EventRoom e WHERE e.active = true AND e.expiresAt < :now")
    List<EventRoom> findExpiredRooms(@Param("now") LocalDateTime now);
}
