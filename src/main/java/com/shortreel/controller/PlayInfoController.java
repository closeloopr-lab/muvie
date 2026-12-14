package com.shortreel.controller;

import com.shortreel.dto.MoviePlayInfoDto;
import com.shortreel.dto.VideoDefinitionDto;
import com.shortreel.model.ContentStatus;
import com.shortreel.model.Episode;
import com.shortreel.repository.EpisodeRepository;
import com.shortreel.service.PaidVideoUnlockService;
import com.shortreel.service.VideoTokenService;
import com.shortreel.dto.UnlockResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

/** Path confirmed from the researched client: /quint/media/playInfo. */
@RestController
public class PlayInfoController {

    private final EpisodeRepository episodeRepository;
    private final PaidVideoUnlockService unlockService;
    private final VideoTokenService videoTokenService;

    public PlayInfoController(EpisodeRepository episodeRepository,
                               PaidVideoUnlockService unlockService,
                               VideoTokenService videoTokenService) {
        this.episodeRepository = episodeRepository;
        this.unlockService = unlockService;
        this.videoTokenService = videoTokenService;
    }

    @GetMapping("/quint/media/playInfo")
    public MoviePlayInfoDto playInfo(@RequestParam String episodeId, @RequestParam Long userId) {
        // DRAFT/ARCHIVED episodes (created/unpublished via the /admin tool)
        // are never playable, even if a client already has the episodeId.
        Episode episode = episodeRepository.findById(episodeId)
                .filter(e -> e.getStatus() == ContentStatus.PUBLISHED)
                .orElseThrow(() -> new NoSuchElementException("unknown episodeId"));

        UnlockResult status = unlockService.checkStatus(userId, episodeId);

        MoviePlayInfoDto dto = new MoviePlayInfoDto();
        dto.setEpisodeId(episode.getEpisodeId());
        dto.setName(episode.getName());
        dto.setCoverHorizontalUrl(episode.getCoverHorizontalUrl());
        dto.setTotalDuration(episode.getTotalDuration());
        dto.setMovieEpisodeOpeningTime(episode.getMovieEpisodeOpeningTime());
        dto.setMovieEpisodeEndingTime(episode.getMovieEpisodeEndingTime());

        if (status == UnlockResult.LOCK) {
            // Locked: no media URL at all, not even an expired one.
            dto.setMediaUrl(null);
            dto.setDefinitionList(List.of());
            return dto;
        }

        dto.setMediaUrl(videoTokenService.resolvePlaybackUrl(episode.getMediaAssetKey()));
        dto.setCurrentDefinition("720p");
        dto.setDefinitionList(List.of(
                new VideoDefinitionDto("480p", "480p", "Standard definition", false, false, false, false),
                new VideoDefinitionDto("720p", "720p", "High definition", false, false, false, false),
                new VideoDefinitionDto("1080p", "1080p", "Full HD", true, true, false, false)
        ));
        return dto;
    }
}
