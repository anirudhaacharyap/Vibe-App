package com.vibeapp.backend.repository;

import com.vibeapp.backend.model.EventRoomMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventRoomMemberRepository extends JpaRepository<EventRoomMember, UUID> {

    List<EventRoomMember> findByEventRoomId(UUID eventRoomId);

    boolean existsByEventRoomIdAndUserId(UUID eventRoomId, UUID userId);

    List<EventRoomMember> findByEventRoomIdAndUserIdIn(UUID eventRoomId, Collection<UUID> userIds);

    /**
     * Find the user's current active event room membership.
     * A user can only be in one active event room at a time.
     */
    @Query("""
        SELECT m FROM EventRoomMember m
        JOIN EventRoom e ON e.id = m.eventRoomId
        WHERE m.userId = :userId
        AND e.active = true
        AND e.expiresAt > :now
        """)
    Optional<EventRoomMember> findActiveRoomForUser(
        @Param("userId") UUID userId,
        @Param("now") LocalDateTime now);
}
