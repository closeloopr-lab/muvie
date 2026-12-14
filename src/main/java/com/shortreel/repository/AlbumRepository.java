package com.shortreel.repository;

import com.shortreel.model.Album;
import com.shortreel.model.ContentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlbumRepository extends JpaRepository<Album, String> {
    List<Album> findByTitleContainingIgnoreCase(String title);

    // Client-facing reads filter on this — PUBLISHED only, never DRAFT/ARCHIVED.
    List<Album> findByStatus(ContentStatus status);
    List<Album> findByStatusAndTitleContainingIgnoreCase(ContentStatus status, String title);

    // Admin-side search/browse: see every status, optionally filtered.
    List<Album> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);
}
