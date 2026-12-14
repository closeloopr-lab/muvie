package com.shortreel.controller.admin;

import com.shortreel.dto.admin.AdminAlbumDto;
import com.shortreel.dto.admin.AdminEpisodeDto;
import com.shortreel.model.Album;
import com.shortreel.model.ContentStatus;
import com.shortreel.model.Episode;
import com.shortreel.repository.AlbumRepository;
import com.shortreel.repository.EpisodeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Series (Album) management for the admin/upload tool: create, edit,
 * archive, and admin-side search/browse (see requirements doc). Sits
 * entirely under /admin/**, authenticated by AdminJwtAuthenticationFilter
 * — unrelated to AlbumController, which is the read-only, PUBLISHED-only
 * client surface.
 *
 * Unlike the client surface, every status (DRAFT/PUBLISHED/ARCHIVED) is
 * visible here by design — an admin has to be able to find and edit their
 * own drafts.
 */
@RestController
@RequestMapping("/admin/albums")
public class AdminAlbumController {

    private final AlbumRepository albumRepository;
    private final EpisodeRepository episodeRepository;

    public AdminAlbumController(AlbumRepository albumRepository, EpisodeRepository episodeRepository) {
        this.albumRepository = albumRepository;
        this.episodeRepository = episodeRepository;
    }

    /** List/search every album regardless of status. Optional ?q= filters by title substring. */
    @GetMapping
    public List<AdminAlbumDto> list(@RequestParam(required = false) String q) {
        List<Album> albums = (q == null || q.isBlank())
                ? albumRepository.findAll()
                : albumRepository.findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(q);
        return albums.stream().map(AdminAlbumDto::from).toList();
    }

    @GetMapping("/{id}")
    public AdminAlbumDto get(@PathVariable String id) {
        return AdminAlbumDto.from(findAlbumOrNotFound(id));
    }

    @PostMapping
    public AdminAlbumDto create(@RequestBody AdminAlbumDto request) {
        Album album = new Album();
        album.setContentId(UUID.randomUUID().toString());
        applyRequest(album, request);
        return AdminAlbumDto.from(albumRepository.save(album));
    }

    @PutMapping("/{id}")
    public AdminAlbumDto update(@PathVariable String id, @RequestBody AdminAlbumDto request) {
        Album album = findAlbumOrNotFound(id);
        applyRequest(album, request);
        return AdminAlbumDto.from(albumRepository.save(album));
    }

    /** Archive is a soft removal (status = ARCHIVED, invisible to clients), not a hard delete — no DELETE endpoint for v1. */
    @PostMapping("/{id}/archive")
    public AdminAlbumDto archive(@PathVariable String id) {
        Album album = findAlbumOrNotFound(id);
        album.setStatus(ContentStatus.ARCHIVED);
        return AdminAlbumDto.from(albumRepository.save(album));
    }

    @GetMapping("/{id}/episodes")
    public List<AdminEpisodeDto> listEpisodes(@PathVariable String id) {
        findAlbumOrNotFound(id); // 404 if the album itself doesn't exist
        return episodeRepository.findByAlbum_ContentIdOrderBySequenceNumberAsc(id).stream()
                .sorted(Comparator.comparing(e -> e.getSequenceNumber() == null ? Integer.MAX_VALUE : e.getSequenceNumber()))
                .map(AdminEpisodeDto::from)
                .toList();
    }

    @PostMapping("/{id}/episodes")
    public AdminEpisodeDto createEpisode(@PathVariable String id, @RequestBody AdminEpisodeDto request) {
        Album album = findAlbumOrNotFound(id);
        Episode episode = new Episode();
        episode.setEpisodeId(UUID.randomUUID().toString());
        episode.setAlbum(album);
        applyEpisodeRequest(episode, request);
        return AdminEpisodeDto.from(episodeRepository.save(episode));
    }

    private Album findAlbumOrNotFound(String id) {
        return albumRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "unknown contentId"));
    }

    private void applyRequest(Album album, AdminAlbumDto request) {
        album.setTitle(request.title);
        album.setCover(request.cover);
        album.setIntro(request.intro);
        album.setCategory(request.category);
        album.setSubType(request.subType);
        if (request.status != null) {
            album.setStatus(request.status);
        }
    }

    // Shared with AdminEpisodeController's PUT /admin/episodes/{id} via package-private visibility.
    static void applyEpisodeRequest(Episode episode, AdminEpisodeDto request) {
        episode.setName(request.name);
        episode.setSequenceNumber(request.sequenceNumber);
        episode.setCoverHorizontalUrl(request.coverHorizontalUrl);
        episode.setPaid(request.paid);
        episode.setPrice(request.price);
        if (request.status != null) {
            episode.setStatus(request.status);
        }
    }
}
