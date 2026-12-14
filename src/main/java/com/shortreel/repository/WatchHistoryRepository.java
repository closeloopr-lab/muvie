package com.shortreel.repository;

import com.shortreel.model.WatchHistoryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WatchHistoryRepository extends JpaRepository<WatchHistoryEntry, Long> {
    Optional<WatchHistoryEntry> findByAppUserIdAndContentId(Long appUserId, String contentId);
    List<WatchHistoryEntry> findByAppUserIdAndContentIdIn(Long appUserId, List<String> contentIds);
    List<WatchHistoryEntry> findByAppUserIdOrderByTimestampDesc(Long appUserId);
}
