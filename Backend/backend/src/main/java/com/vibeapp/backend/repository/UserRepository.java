package com.vibeapp.backend.repository;

import com.vibeapp.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * User Repository — Spring Data JPA interface.
 *
 * HOW DOES THIS WORK WITHOUT AN IMPLEMENTATION?
 * Spring Data JPA reads the method NAME and automatically
 * generates the SQL query at startup. For example:
 *
 *   findByEmail(String email)
 *     → SELECT * FROM users WHERE email = ?
 *
 * You only need to write the interface — Spring writes the
 * implementation class for you. This is one of Spring's most
 * powerful features.
 *
 * JpaRepository<User, UUID> means:
 *   - User: the entity type this repository manages
 *   - UUID: the type of the entity's primary key (@Id field)
 *
 * You get these methods for free (from JpaRepository):
 *   - save(user)         → INSERT or UPDATE
 *   - findById(uuid)     → SELECT by primary key
 *   - findAll()          → SELECT all users
 *   - deleteById(uuid)   → DELETE by primary key
 *   - count()            → SELECT COUNT(*)
 *   ... and many more
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Find a user by their email address.
     * Used during login and by the JWT auth filter to load
     * the user from the token's subject claim.
     *
     * Returns Optional<User> because the email might not exist.
     * The caller must handle the "not found" case explicitly.
     */
    Optional<User> findByEmail(String email);

    /**
     * Find all users within a given radius of a point.
     *
     * This is a NATIVE SQL QUERY (runs raw SQL, not JPQL) because
     * we need PostGIS functions that Hibernate doesn't support in
     * JPQL/HQL. Here's what each part does:
     *
     * SELECT u.*, ST_Distance(...) AS distance_meters
     *   → Selects all User columns PLUS the computed distance.
     *     ST_Distance returns the geodesic distance in METRES
     *     between two geography objects.
     *
     * ST_MakePoint(:lng, :lat)
     *   → Creates a PostGIS Point from coordinates.
     *     IMPORTANT: PostGIS uses (x, y) = (longitude, latitude)
     *     which is the OPPOSITE of what Google Maps shows!
     *     lng comes FIRST, lat comes SECOND.
     *
     * ::geography
     *   → Casts the geometry to the geography type.
     *     Without this cast, ST_Distance returns degrees (useless).
     *     With it, ST_Distance returns metres along the Earth's
     *     surface using a proper spheroid model.
     *
     * WHERE u.location IS NOT NULL
     *   → Skip users who haven't set their location yet.
     *
     * AND u.id != :currentUserId
     *   → Don't show yourself in your own feed!
     *
     * ST_DWithin(a, b, radius)
     *   → Returns TRUE if 'a' is within 'radius' metres of 'b'.
     *     This is the KEY performance function — it uses a
     *     spatial index (GiST) under the hood. Without it,
     *     PostgreSQL would have to compute ST_Distance for
     *     EVERY user in the database. ST_DWithin uses the
     *     index to quickly eliminate faraway users.
     *
     * ORDER BY distance_meters ASC
     *   → Closest users first.
     *
     * WHY nativeQuery = true?
     *   JPQL doesn't support PostGIS functions natively.
     *   Native queries let us write raw PostgreSQL SQL.
     *   The tradeoff: we get Object[] rows instead of typed
     *   entities, so we need manual mapping in the service layer.
     */
    @Query(value = """
        SELECT u.id, u.name, u.age, u.bio, u.intent,
               ST_Distance(u.location::geography,
                           ST_MakePoint(:lng, :lat)::geography)
               AS distance_meters
        FROM users u
        WHERE u.location IS NOT NULL
          AND u.id != :currentUserId
          AND ST_DWithin(
                u.location::geography,
                ST_MakePoint(:lng, :lat)::geography,
                :radiusMeters
              )
        ORDER BY distance_meters ASC
        """, nativeQuery = true)
    List<Object[]> findUsersWithinDistance(
        @Param("lat") double lat,
        @Param("lng") double lng,
        @Param("radiusMeters") double radiusMeters,
        @Param("currentUserId") UUID currentUserId
    );

    List<User> findAllById(Iterable<UUID> ids);
}
