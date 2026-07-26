package com.vibeapp.backend.repository;

import com.vibeapp.backend.model.MusicProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;


@Repository
public interface MusicProfileRepository extends JpaRepository<MusicProfile, UUID> {
    Optional<MusicProfile> findByUserId(UUID userId);
    List<MusicProfile> findByUserIdIn(List<UUID> userIds);
}
