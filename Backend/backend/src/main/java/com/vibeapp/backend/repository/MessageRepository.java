package com.vibeapp.backend.repository;

import com.vibeapp.backend.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Message Repository — Queries for chat messages.
 *
 * Spring Data method name breakdown:
 *   findByMatchIdOrderBySentAtAsc(UUID matchId)
 *     ↓ Spring generates:
 *   SELECT * FROM messages
 *   WHERE match_id = ?
 *   ORDER BY sent_at ASC
 *
 * "Asc" = oldest messages first (chronological order),
 * which is how chat apps display messages — earliest at
 * the top, newest at the bottom.
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {

    /**
     * Get all messages for a match, in chronological order.
     * Used by the REST endpoint to load chat history.
     */
    List<Message> findByMatchIdOrderBySentAtAsc(UUID matchId);
}
