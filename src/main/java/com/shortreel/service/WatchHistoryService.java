package com.shortreel.service;

import com.shortreel.dto.AddWatchHistoryItemDto;
import com.shortreel.dto.MovieHistoryDto;
import com.shortreel.model.WatchHistoryEntry;
import com.shortreel.repository.WatchHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implements the server side of:
 *  - POST /quint/behavior/app/addWatchHistory (batched progress upload)
 *  - GET  /quint/behavior/app/findBatchWatchHistory (progress read-back)
 * Both paths and HTTP methods confirmed from the researched client's own
 * Retrofit service interface. This project's own persistence/business logic.
 */
@Service
public class WatchHistoryService {

    private final WatchHistoryRepository repository;

    public WatchHistoryService(WatchHistoryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void addBatch(Long appUserId, List<AddWatchHistoryItemDto> items) {
        for (AddWatchHistoryItemDto item : items) {
            WatchHistoryEntry entry = repository.findByAppUserIdAndContentId(appUserId, item.contentId)
                    .orElseGet(WatchHistoryEntry::new);
            entry.setAppUserId(appUserId);
            entry.setContentId(item.contentId);
            entry.setContentEpisodeId(item.contentEpisodeId);
            entry.setEpisodeNo(item.episodeNo);
            entry.setCategory(item.category);
            entry.setSubType(item.subType);
            entry.setDramaType(item.dramaType);
            entry.setSeriesName(item.seriesName);
            entry.setProgress(item.progress);
            entry.setPlayTime(item.playTime);
            entry.setTotalDuration(item.totalDuration);
            entry.setTimestamp(item.timestamp);
            repository.save(entry);
        }
    }

    /**
     * The real client's findBatchWatchHistory call takes no parameters at
     * all (confirmed from the Retrofit interface) — the server must resolve
     * the user purely from the session/auth context. This project has no
     * session layer yet, so it keeps the userId-request-param convention
     * used by the other controllers here instead.
     */
    public List<MovieHistoryDto> findAll(Long appUserId) {
        return repository.findByAppUserIdOrderByTimestampDesc(appUserId).stream()
                .map(WatchHistoryService::toDto)
                .collect(Collectors.toList());
    }

    private static MovieHistoryDto toDto(WatchHistoryEntry e) {
        MovieHistoryDto dto = new MovieHistoryDto();
        dto.contentId = e.getContentId();
        dto.contentEpisodeId = e.getContentEpisodeId();
        dto.episodeNo = e.getEpisodeNo();
        dto.category = e.getCategory();
        dto.subType = e.getSubType();
        dto.dramaType = e.getDramaType();
        dto.seriesName = e.getSeriesName();
        dto.progress = e.getProgress() == null ? 0 : e.getProgress();
        dto.playTime = e.getPlayTime();
        dto.totalDuration = e.getTotalDuration();
        dto.timestamp = e.getTimestamp();
        return dto;
    }
}
