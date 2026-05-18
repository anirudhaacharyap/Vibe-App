package com.vibeapp.backend.repository;

import com.vibeapp.backend.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Match Repository — Queries for mutual matches.
 *
 * Unlike SwipeRepository (which uses method-name queries),
 * this repository uses @Query with JPQL (Java Persistence
 * Query Language) because the queries need OR logic that
 * method names can't express cleanly.
 *
 * JPQL vs SQL:
 *   - JPQL uses Java entity/field names (Match, userAId)
 *   - SQL uses table/column names (matches, user_a_id)
 *   - JPQL is database-agnostic (works on MySQL, PostgreSQL, etc.)
 */
@Repository
public interface MatchRepository extends JpaRepository<Match, UUID> {

    /**
     * Find all matches where this user is involved.
     *
     * A user can be on EITHER side of a match (userA or userB),
     * so we need an OR condition. With method-name queries,
     * this would be: findByUserAIdOrUserBId(userId, userId)
     * — but passing the same ID twice is awkward. JPQL is cleaner.
     *
     * Note: "Match" refers to the Java class name, and "m.userAId"
     * refers to the Java field name — NOT the database column name.
     */
    @Query("SELECT m FROM Match m WHERE m.userAId = :userId OR m.userBId = :userId")
    List<Match> findAllByUserId(@Param("userId") UUID userId);

    /**
     * Check if a match already exists between two users.
     *
     * Since User A matched with User B is the same as User B
     * matched with User A, we check BOTH orderings with OR.
     * COUNT(m) > 0 returns a boolean directly.
     *
     * This prevents duplicate match records if processSwipe
     * is called twice rapidly (race condition protection).
     */
    @Query("SELECT COUNT(m) > 0 FROM Match m WHERE " +
           "(m.userAId = :a AND m.userBId = :b) OR " +
           "(m.userAId = :b AND m.userBId = :a)")
    boolean existsBetweenUsers(@Param("a") UUID a, @Param("b") UUID b);

    /**
     * Find all matches between a given user and a list of other users.
     * This allows batched fetching to prevent N+1 queries.
     */
    @Query("SELECT m FROM Match m WHERE " +
           "(m.userAId = :userId AND m.userBId IN :otherIds) OR " +
           "(m.userBId = :userId AND m.userAId IN :otherIds)")
    List<Match> findMatchesWithUsers(@Param("userId") UUID userId, @Param("otherIds") List<UUID> otherIds);
}
