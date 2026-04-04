package com.vibeapp.backend.repository;

import com.vibeapp.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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
}
