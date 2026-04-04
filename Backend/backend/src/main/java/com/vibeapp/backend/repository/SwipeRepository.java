package com.vibeapp.backend.repository;

import com.vibeapp.backend.model.Swipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Swipe Repository — Queries for swipe actions.
 *
 * HOW SPRING DATA JPA METHOD NAMES WORK:
 * Spring reads the method name and generates the SQL automatically.
 * It splits the name at "By", "And", "Or" keywords:
 *
 *   existsBySwipedIdAndSwiperId(UUID swipedId, UUID swiperId)
 *     ↓ Spring generates:
 *   SELECT COUNT(*) > 0 FROM swipes
 *   WHERE swiped_id = ? AND swiper_id = ?
 *
 *   findBySwipedIdAndSwiperIdAndDirection(...)
 *     ↓ Spring generates:
 *   SELECT * FROM swipes
 *   WHERE swiped_id = ? AND swiper_id = ? AND direction = ?
 *
 * The parameter ORDER must match the order the field names
 * appear in the method name. Spring maps them left to right.
 */
@Repository
public interface SwipeRepository extends JpaRepository<Swipe, UUID> {

    /**
     * Check if a swipe already exists (prevents duplicate swipes).
     *
     * We check by (swiperId, swipedId) pair — a user can only
     * swipe once on each profile. Direction doesn't matter here;
     * even if they swiped "pass" before, they can't re-swipe "like".
     */
    boolean existsBySwipedIdAndSwiperId(UUID swipedId, UUID swiperId);

    /**
     * Check if the OTHER user already swiped "like" on THIS user.
     *
     * Used for match detection:
     *   - User A likes User B  → save swipe
     *   - Then check: did User B already like User A?
     *   - If yes → it's a match!
     *
     * The parameter names here are intentionally "reversed":
     *   swipedId = the person who was swiped on (User A, in the
     *              OTHER user's swipe record, B swiped ON A)
     *   swiperId = the person who swiped (User B did the swiping)
     *
     * Returns Optional because the swipe might not exist yet.
     */
    Optional<Swipe> findBySwipedIdAndSwiperIdAndDirection(
        UUID swipedId, UUID swiperId, String direction
    );
}
