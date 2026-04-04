package com.vibeapp.backend.security;

import com.vibeapp.backend.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom UserDetailsService implementation.
 *
 * WHAT IS UserDetailsService?
 * It's a Spring Security interface with ONE method:
 *   loadUserByUsername(String username)
 *
 * Spring Security calls this during authentication to load
 * the user from your data store. The "username" in our case
 * is the user's email address.
 *
 * WHY IS THIS NEEDED?
 * Spring Security doesn't know how to find users in YOUR database.
 * This class is the bridge: Security asks "who is user X?",
 * we look them up in PostgreSQL, and return the User entity
 * (which implements UserDetails).
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Load a user by their email address.
     *
     * @param email the email to look up (Spring calls this "username")
     * @return the User entity (which implements UserDetails)
     * @throws UsernameNotFoundException if no user exists with this email
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + email
                ));
    }
}
