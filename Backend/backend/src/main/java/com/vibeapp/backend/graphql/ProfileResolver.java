package com.vibeapp.backend.graphql;

import com.vibeapp.backend.dto.graphql.UserProfileDto;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.service.ProfileGraphQLService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.util.UUID;

/**
 * Profile Resolver — GraphQL Entrypoints for User Profiles.
 * Note the @Controller annotation (typical REST uses @RestController).
 */
@Controller
public class ProfileResolver {

    private final ProfileGraphQLService profileGraphQLService;

    public ProfileResolver(ProfileGraphQLService profileGraphQLService) {
        this.profileGraphQLService = profileGraphQLService;
    }

    /**
     * Maps to `fullProfile(userId: ID!)` in schema.graphqls
     */
    @QueryMapping
    public UserProfileDto fullProfile(@Argument String userId, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return profileGraphQLService.getFullProfile(UUID.fromString(userId), currentUser.getId());
    }

    /**
     * Maps to `myProfile` in schema.graphqls
     */
    @QueryMapping
    public UserProfileDto myProfile(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return profileGraphQLService.getMyProfile(currentUser.getId());
    }
}
