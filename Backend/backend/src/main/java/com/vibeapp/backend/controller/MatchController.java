package com.vibeapp.backend.controller;

import com.vibeapp.backend.dto.MatchDto;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.service.MatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Match Controller — Returns the current user's matches.
 *
 * GET /api/matches — List all mutual matches.
 *
 * The "Matches" screen in the mobile app shows everyone
 * you've mutually liked. Tapping a match opens the chat.
 */
@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    /**
     * Get all matches for the currently authenticated user.
     *
     * Response example:
     * [
     *   {
     *     "matchId": "uuid",
     *     "otherUserId": "uuid",
     *     "otherUserName": "Vibhas",
     *     "otherUserAge": 21,
     *     "otherUserBio": null,
     *     "matchedAt": "2026-04-04T07:50:00"
     *   }
     * ]
     */
    @GetMapping
    public ResponseEntity<List<MatchDto>> getMatches() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        List<MatchDto> matches = matchService.getMatchesForUser(currentUser.getId());
        return ResponseEntity.ok(matches);
    }
}
