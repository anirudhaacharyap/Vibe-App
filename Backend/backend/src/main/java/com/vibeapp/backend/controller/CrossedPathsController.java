package com.vibeapp.backend.controller;

import com.vibeapp.backend.dto.CrossedPathDto;
import com.vibeapp.backend.model.Encounter;
import com.vibeapp.backend.model.User;
import com.vibeapp.backend.repository.EncounterRepository;
import com.vibeapp.backend.repository.MatchRepository;
import com.vibeapp.backend.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * CrossedPathsController — Exposes the revealed encounters.
 */
@RestController
@RequestMapping("/api/encounters")
public class CrossedPathsController {

    private final EncounterRepository encounterRepository;
    private final UserRepository userRepository;
    private final MatchRepository matchRepository;

    public CrossedPathsController(EncounterRepository encounterRepository,
                                  UserRepository userRepository,
                                  MatchRepository matchRepository) {
        this.encounterRepository = encounterRepository;
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
    }

    /**
     * Get 4-hour-aged encounters for the logged in user.
     */
    @GetMapping("/crossed-paths")
    public ResponseEntity<List<CrossedPathDto>> getCrossedPaths() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        List<Encounter> elements = encounterRepository.findRevealedForUser(currentUser.getId());
        List<CrossedPathDto> dtos = new ArrayList<>();

        for (Encounter enc : elements) {
            UUID otherUserId = enc.getUserAId().equals(currentUser.getId()) ? enc.getUserBId() : enc.getUserAId();
            
            User otherUser = userRepository.findById(otherUserId).orElse(null);
            if (otherUser == null) {
                continue;
            }

            boolean alreadyMatched = matchRepository.existsBetweenUsers(currentUser.getId(), otherUserId);

            dtos.add(new CrossedPathDto(
                    enc.getId(),
                    otherUser.getId(),
                    otherUser.getName(), // Map age or profile info appropriately here
                    25, // Mocked age until Profile gets expanded age fields next week
                    enc.getEncounteredAt(),
                    "Nearby",
                    alreadyMatched
            ));
        }

        return ResponseEntity.ok(dtos);
    }
}
