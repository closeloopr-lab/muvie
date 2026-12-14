package com.shortreel.repository;

import com.shortreel.model.Episode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {
    Optional<Episode> findBySeriesIdAndEpisodeNumber(Long seriesId, int episodeNumber);
}
