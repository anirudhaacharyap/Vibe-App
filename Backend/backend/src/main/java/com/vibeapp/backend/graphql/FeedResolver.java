package com.vibeapp.backend.graphql;

import com.vibeapp.backend.dto.FeedCardDto;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.service.FeedService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * Feed Resolver — GraphQL Entrypoint for the Swipe Deck.
 */
@Controller
public class FeedResolver {

    private final FeedService feedService;

    public FeedResolver(FeedService feedService) {
        this.feedService = feedService;
    }

    /**
     * Maps to `feed(lat: Float!, lng: Float!, limit: Int): [FeedCard]` in schema.graphqls
     */
    @QueryMapping
    public List<FeedCardDto> feed(@Argument Double lat,
                                  @Argument Double lng,
                                  @Argument Integer limit,
                                  Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        int feedLimit = limit != null ? limit : 20;

        return feedService.getFeed(currentUser.getId(), lat, lng, feedLimit);
    }
}
