package com.shortreel.repository;

import com.shortreel.model.Episode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EpisodeRepository extends JpaRepository<Episode, String> {
    List<Episode> findByAlbum_ContentIdOrderBySequenceNumberAsc(String contentId);
}
