package com.shortreel.repository;

import com.shortreel.model.ContentStatus;
import com.shortreel.model.Episode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EpisodeRepository extends JpaRepository<Episode, String> {
    List<Episode> findByAlbum_ContentIdOrderBySequenceNumberAsc(String contentId);

    // Client-facing reads filter on this — PUBLISHED only.
    List<Episode> findByAlbum_ContentIdAndStatusOrderBySequenceNumberAsc(String contentId, ContentStatus status);
}
