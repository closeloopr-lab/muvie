package com.shortreel.controller;

import com.shortreel.model.AppUser;
import com.shortreel.model.Episode;
import com.shortreel.repository.EpisodeRepository;
import com.shortreel.service.UnlockService;
import com.shortreel.service.VideoTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * The one endpoint the whole unlock economy exists to protect: you only ever
 * get a playback URL for an episode you're entitled to, and that URL expires
 * in minutes — so it can't be scraped, shared, or hot-linked the way a bare
 * CDN URL could be.
 */
@RestController
@RequestMapping("/api/playback")
public class PlaybackController {

    private final EpisodeRepository episodeRepo;
    private final UnlockService unlockService;
    private final VideoTokenService videoTokenService;

    public PlaybackController(EpisodeRepository episodeRepo, UnlockService unlockService,
                               VideoTokenService videoTokenService) {
        this.episodeRepo = episodeRepo;
        this.unlockService = unlockService;
        this.videoTokenService = videoTokenService;
    }

    public record PlaybackResponse(String url, long expiresInSeconds) {}

    @GetMapping("/{episodeId}")
    public PlaybackResponse getPlaybackUrl(@PathVariable Long episodeId,
                                            @RequestParam Long userId) {
        Episode episode = episodeRepo.findById(episodeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "episode not found"));

        if (!unlockService.isUnlocked(userId, episodeId, episode)) {
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED,
                    "episode is locked — unlock with coins, an ad, or VIP first");
        }

        String url = videoTokenService.generateSignedPlaybackUrl(episode.getMediaAssetKey());
        return new PlaybackResponse(url, 300);
    }
}
