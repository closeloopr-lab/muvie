package com.shortreel.controller.admin;

import com.shortreel.dto.admin.AdminEpisodeDto;
import com.shortreel.dto.admin.EpisodeVideoStatusDto;
import com.shortreel.dto.admin.VideoRegisterRequestDto;
import com.shortreel.model.Episode;
import com.shortreel.repository.EpisodeRepository;
import com.shortreel.service.CloudflareStreamService;
import com.shortreel.service.VideoTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/**
 * Episode management (edit/reorder) and video upload/processing for the
 * admin/upload tool. Sits entirely under /admin/**, same auth boundary as
 * AdminAlbumController.
 *
 * POST /admin/episodes/{id}/video is the one endpoint that talks to
 * Cloudflare Stream (see CloudflareStreamService / README for why
 * Cloudflare Stream over Mux) — it accepts either a multipart file
 * (proxied to Cloudflare's direct-creator-upload) or a JSON
 * {"sourceUrl": "..."} body (registered via Cloudflare's copy-from-URL
 * endpoint), never both.
 */
@RestController
@RequestMapping("/admin/episodes")
public class AdminEpisodeController {

    private final EpisodeRepository episodeRepository;
    private final CloudflareStreamService cloudflareStreamService;
    private final VideoTokenService videoTokenService;

    public AdminEpisodeController(EpisodeRepository episodeRepository,
                                   CloudflareStreamService cloudflareStreamService,
                                   VideoTokenService videoTokenService) {
        this.episodeRepository = episodeRepository;
        this.cloudflareStreamService = cloudflareStreamService;
        this.videoTokenService = videoTokenService;
    }

    @GetMapping("/{id}")
    public AdminEpisodeDto get(@PathVariable String id) {
        return AdminEpisodeDto.from(findEpisodeOrNotFound(id));
    }

    @PutMapping("/{id}")
    public AdminEpisodeDto update(@PathVariable String id, @RequestBody AdminEpisodeDto request) {
        Episode episode = findEpisodeOrNotFound(id);
        AdminAlbumController.applyEpisodeRequest(episode, request);
        return AdminEpisodeDto.from(episodeRepository.save(episode));
    }

    /**
     * Upload (multipart file, field name "file") or register (JSON
     * {"sourceUrl": "..."}) a video for this episode. Exactly one of the
     * two should be sent per call — pick the overload based on
     * Content-Type, which Spring does automatically via @RequestParam vs
     * @RequestBody on separate mappings consuming different media types.
     */
    @PostMapping(value = "/{id}/video", consumes = "multipart/form-data")
    public AdminEpisodeDto uploadVideoFile(@PathVariable String id, @RequestParam("file") MultipartFile file) {
        Episode episode = findEpisodeOrNotFound(id);
        try {
            CloudflareStreamService.UploadResult result = cloudflareStreamService.uploadVideo(file);
            episode.setMediaAssetKey(VideoTokenService.CLOUDFLARE_STREAM_PREFIX + result.cloudflareUid());
            return AdminEpisodeDto.from(episodeRepository.save(episode));
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudflare Stream upload failed: " + e.getMessage(), e);
        }
    }

    @PostMapping(value = "/{id}/video", consumes = "application/json")
    public AdminEpisodeDto registerVideoFromUrl(@PathVariable String id, @RequestBody VideoRegisterRequestDto request) {
        Episode episode = findEpisodeOrNotFound(id);
        if (request.sourceUrl == null || request.sourceUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sourceUrl is required");
        }
        try {
            CloudflareStreamService.UploadResult result = cloudflareStreamService.registerFromUrl(request.sourceUrl);
            episode.setMediaAssetKey(VideoTokenService.CLOUDFLARE_STREAM_PREFIX + result.cloudflareUid());
            return AdminEpisodeDto.from(episodeRepository.save(episode));
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudflare Stream registration failed: " + e.getMessage(), e);
        }
    }

    /** Processing-status poll backing the admin SPA's Uploading -> Processing -> Ready indicator. */
    @GetMapping("/{id}/status")
    public EpisodeVideoStatusDto status(@PathVariable String id) {
        Episode episode = findEpisodeOrNotFound(id);
        String mediaAssetKey = episode.getMediaAssetKey();

        if (mediaAssetKey == null || mediaAssetKey.isBlank()) {
            return new EpisodeVideoStatusDto("NOT_UPLOADED", null, null);
        }
        if (!mediaAssetKey.startsWith(VideoTokenService.CLOUDFLARE_STREAM_PREFIX)) {
            // Episode has a legacy/placeholder mediaAssetKey (seeded before
            // Cloudflare Stream was wired up) — treat it as already ready.
            return new EpisodeVideoStatusDto("READY", null, videoTokenService.resolvePlaybackUrl(mediaAssetKey));
        }

        String uid = mediaAssetKey.substring(VideoTokenService.CLOUDFLARE_STREAM_PREFIX.length());
        try {
            CloudflareStreamService.VideoStatus cfStatus = cloudflareStreamService.getStatus(uid);
            String playbackUrl = cfStatus.state() == CloudflareStreamService.ProcessingState.READY
                    ? videoTokenService.resolvePlaybackUrl(mediaAssetKey)
                    : null;
            return new EpisodeVideoStatusDto(cfStatus.state().name(), cfStatus.errorMessage(), playbackUrl);
        } catch (RestClientException e) {
            return new EpisodeVideoStatusDto("ERROR", e.getMessage(), null);
        }
    }

    private Episode findEpisodeOrNotFound(String id) {
        return episodeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "unknown episodeId"));
    }
}
