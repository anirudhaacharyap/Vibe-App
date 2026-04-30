package com.vibeapp.backend.service;

import com.vibeapp.backend.dto.SwipeResponse;
import com.vibeapp.backend.metrics.VibeMetrics;
import com.vibeapp.backend.model.Match;
import com.vibeapp.backend.model.Swipe;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.MatchRepository;
import com.vibeapp.backend.repository.SwipeRepository;
import com.vibeapp.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Swipe Service — Processes swipe actions and detects matches.
 *
 * This is the most important business logic in the app.
 * When a user swipes "like", we check if the other user
 * already liked them back. If so → it's a match!
 *
 * @Transactional is CRITICAL here because processSwipe does
 * TWO database writes (save swipe + save match). If the match
 * save fails, we need the swipe save to ALSO roll back.
 * Without @Transactional, you'd end up with a swipe recorded
 * but no match — a broken state.
 *
 * HOW @Transactional WORKS:
 *   1. Spring starts a database transaction before the method
 *   2. All database operations happen inside that transaction
 *   3. If the method completes normally → COMMIT (both saves persist)
 *   4. If any exception is thrown → ROLLBACK (neither save persists)
 *
 * IMPORTANT: @Transactional only works on Spring-managed beans
 * (classes annotated with @Service, @Component, etc.) because
 * Spring creates a proxy around the class to handle transactions.
 * If you forget @Service, the annotation silently does nothing!
 */
@Service
public class SwipeService {

    private final SwipeRepository swipeRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final VibeMetrics vibeMetrics;

    public SwipeService(SwipeRepository swipeRepository,
                        MatchRepository matchRepository,
                        UserRepository userRepository,
                        NotificationService notificationService,
                        VibeMetrics vibeMetrics) {
        this.swipeRepository = swipeRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.vibeMetrics = vibeMetrics;
    }

    /**
     * Process a swipe action and check for a match.
     *
     * @param swiperId  UUID of the user who is swiping
     * @param swipedId  UUID of the user being swiped on
     * @param direction "like" or "pass"
     * @return SwipeResponse indicating if a match was created
     */
    @Transactional
    public SwipeResponse processSwipe(UUID swiperId, UUID swipedId, String direction) {

        // 1. Validate: does the swiped user exist?
        userRepository.findById(swipedId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Prevent self-swipe (can't like your own profile!)
        if (swiperId.equals(swipedId)) {
            throw new RuntimeException("Cannot swipe on yourself");
        }

        // 3. Prevent duplicate swipe (already swiped on this profile)
        if (swipeRepository.existsBySwipedIdAndSwiperId(swipedId, swiperId)) {
            throw new RuntimeException("Already swiped on this user");
        }

        // 4. Save the swipe to the database
        Swipe swipe = new Swipe();
        swipe.setSwiperId(swiperId);
        swipe.setSwipedId(swipedId);
        swipe.setDirection(direction);
        swipeRepository.save(swipe);

        // 5. If it's a "pass", we're done — no match detection needed
        if ("pass".equals(direction)) {
            vibeMetrics.recordSwipePass();
            return new SwipeResponse(false, null, "Swipe recorded");
        }

        // 6. It's a "like"
        vibeMetrics.recordSwipeLike();

        // 6. It's a "like" — check if the other user already liked us back
        //
        // We're asking: "Did swipedId (the other user) swipe 'like'
        // on swiperId (the current user) earlier?"
        //
        // In the OTHER user's swipe record:
        //   - swiperId = the other user (they did the swiping)
        //   - swipedId = the current user (they were swiped on)
        //
        // So we call: findBySwipedIdAndSwiperIdAndDirection(
        //   swiperId,    ← current user was the "swiped" person
        //   swipedId,    ← other user was the "swiper"
        //   "like"       ← they swiped right
        // )
        Optional<Swipe> mutualLike = swipeRepository
            .findBySwipedIdAndSwiperIdAndDirection(swiperId, swipedId, "like");

        if (mutualLike.isPresent()) {
            // Double-check: does a match already exist?
            // (Protects against race conditions — two rapid swipes)
            if (!matchRepository.existsBetweenUsers(swiperId, swipedId)) {
                // 🎉 IT'S A MATCH! Create and save it.
                Match match = new Match();
                match.setUserAId(swiperId);
                match.setUserBId(swipedId);
                Match savedMatch = matchRepository.save(match);
                vibeMetrics.recordMatch();

                // 🔔 Notify BOTH users of the match via FCM
                String otherUserName = userRepository.findById(swipedId)
                        .map(User::getName).orElse("Someone");
                notificationService.sendNotification(
                        swiperId,
                        NotificationPayloads.matchTitle(),
                        NotificationPayloads.matchBody(otherUserName),
                        NotificationPayloads.matchData(
                                savedMatch.getId().toString(), otherUserName));

                String swiperName = userRepository.findById(swiperId)
                        .map(User::getName).orElse("Someone");
                notificationService.sendNotification(
                        swipedId,
                        NotificationPayloads.matchTitle(),
                        NotificationPayloads.matchBody(swiperName),
                        NotificationPayloads.matchData(
                                savedMatch.getId().toString(), swiperName));

                return new SwipeResponse(true, savedMatch.getId(), "It's a match!");
            }
        }

        // No mutual like (yet) — just record the swipe
        return new SwipeResponse(false, null, "Swipe recorded");
    }
}
