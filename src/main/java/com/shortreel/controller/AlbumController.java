package com.shortreel.controller;

import com.shortreel.dto.AlbumItemDto;
import com.shortreel.model.Album;
import com.shortreel.model.ContentStatus;
import com.shortreel.repository.AlbumRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Paths below are the real ones confirmed by grepping string literals in the
 * researched client's own compiled code (/quint/album/home, /quint/album/detail) —
 * not invented. Only the request handling behind them is this project's own.
 *
 * Every read here is filtered to ContentStatus.PUBLISHED: DRAFT/ARCHIVED
 * albums (created via the /admin/albums tool) never reach a client, by
 * design — see the admin/upload requirements doc.
 */
@RestController
public class AlbumController {

    private final AlbumRepository albumRepository;

    public AlbumController(AlbumRepository albumRepository) {
        this.albumRepository = albumRepository;
    }

    /** Catalog/home feed. The real client's home feed is far richer (modules, rankings, recommendations) — this is a minimal flat list. */
    @GetMapping("/quint/album/home")
    public List<AlbumItemDto> home() {
        return albumRepository.findByStatus(ContentStatus.PUBLISHED).stream().map(this::toDto).toList();
    }

    @GetMapping("/quint/album/detail")
    public AlbumItemDto detail(@RequestParam String contentId) {
        Album album = albumRepository.findById(contentId)
                .filter(a -> a.getStatus() == ContentStatus.PUBLISHED)
                .orElseThrow(() -> new NoSuchElementException("unknown contentId"));
        return toDto(album);
    }

    private AlbumItemDto toDto(Album album) {
        return new AlbumItemDto(
                album.getContentId(), album.getTitle(), album.getCover(),
                album.getIntro(), album.getCategory(), album.getSubType());
    }
}
