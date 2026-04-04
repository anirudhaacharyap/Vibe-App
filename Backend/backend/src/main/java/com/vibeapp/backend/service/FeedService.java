package com.vibeapp.backend.service;

import com.vibeapp.backend.dto.FeedCardDto;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Feed Service — Generates the swipe feed for a user.
 *
 * The feed shows nearby users ranked by a combination of
 * proximity and music taste similarity (placeholder for now).
 *
 * HOW IT WORKS:
 *   1. Query PostgreSQL/PostGIS for users within 15 km
 *   2. Map each database row to a FeedCardDto (with scoring)
 *   3. Sort by finalScore descending (best matches first)
 *   4. Return the top N results
 */
@Service
public class FeedService {

    /**
     * Search radius in metres. 15 km is wide enough to find
     * nearby users in a city, but narrow enough to keep results
     * relevant. In rural areas, you might want to increase this.
     */
    private static final double DEFAULT_RADIUS_METERS = 15_000;

    private final UserRepository userRepository;

    public FeedService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Get the swipe feed for the current user.
     *
     * @param currentUserId  UUID of the logged-in user
     * @param lat            User's current latitude
     * @param lng            User's current longitude
     * @param limit          Max number of cards to return
     * @return Sorted list of FeedCardDto objects
     */
    public List<FeedCardDto> getFeed(UUID currentUserId,
                                     double lat,
                                     double lng,
                                     int limit) {

        // Step 1: Run the PostGIS spatial query
        List<Object[]> rows = userRepository.findUsersWithinDistance(
            lat, lng, DEFAULT_RADIUS_METERS, currentUserId
        );

        // Step 2: Map each Object[] row to a FeedCardDto
        //
        // NATIVE QUERY ROW MAPPING:
        // Our query now selects EXPLICIT columns (not u.*) so the
        // order is always predictable regardless of how Hibernate
        // created the table:
        //
        //   Index 0: id              (UUID)
        //   Index 1: name            (String)
        //   Index 2: age             (Integer)
        //   Index 3: bio             (String, nullable)
        //   Index 4: intent          (String)
        //   Index 5: distance_meters (Double, computed)
        //
        // WHY NOT SELECT u.*?
        // Hibernate's ddl-auto creates columns in an unpredictable
        // order (often alphabetical, not declaration order).
        // Using u.* caused a ClassCastException because row[6]
        // was an Integer (age) not a String (intent). Selecting
        // explicit columns avoids this and also avoids pulling
        // sensitive data (password) into memory.

        List<FeedCardDto> feedCards = new ArrayList<>();

        for (Object[] row : rows) {
            User user = new User();
            user.setId((UUID) row[0]);
            user.setName((String) row[1]);
            user.setAge((Integer) row[2]);
            user.setBio((String) row[3]);
            user.setIntent((String) row[4]);

            double distanceMeters = ((Number) row[5]).doubleValue();

            feedCards.add(FeedCardDto.from(user, distanceMeters));
        }

        // Step 3: Sort by finalScore descending (best matches first)
        feedCards.sort(Comparator.comparingDouble(FeedCardDto::getFinalScore).reversed());

        // Step 4: Return only the top 'limit' results
        if (feedCards.size() > limit) {
            return feedCards.subList(0, limit);
        }

        return feedCards;
    }
}
