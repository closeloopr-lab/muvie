package com.shortreel.repository;

import com.shortreel.model.EpisodeUnlock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EpisodeUnlockRepository extends JpaRepository<EpisodeUnlock, Long> {
    Optional<EpisodeUnlock> findByAppUser_IdAndEpisodeId(Long appUserId, String episodeId);
}
