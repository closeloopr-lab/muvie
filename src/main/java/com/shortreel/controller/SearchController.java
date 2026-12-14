package com.shortreel.controller;

import com.shortreel.dto.*;
import com.shortreel.model.Album;
import com.shortreel.model.ContentStatus;
import com.shortreel.repository.AlbumRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Covers /aggregation/search/*, /quint/search/*, and /cms/app/search/*.
 * Paths and HTTP methods confirmed from the researched client's own
 * Retrofit interface. Album/content search is real — it queries the real
 * catalog this project already has (AlbumRepository) by title substring.
 * Star/talk/user search, autocomplete ("Lenovo"), tag lists, and rankings
 * are honest placeholders — those catalogs don't exist in this project.
 */
@RestController
public class SearchController {

    private final AlbumRepository albumRepository;

    public SearchController(AlbumRepository albumRepository) {
        this.albumRepository = albumRepository;
    }

    // PUBLISHED only — DRAFT/ARCHIVED albums never reach a client, search included.
    private List<AlbumItemDto> searchAlbums(String keyword) {
        if (keyword == null || keyword.isBlank()) return List.of();
        return albumRepository.findByStatusAndTitleContainingIgnoreCase(ContentStatus.PUBLISHED, keyword)
                .stream().map(this::toDto).toList();
    }

    @PostMapping("/aggregation/search/searchAlbum")
    public List<AlbumItemDto> searchAlbum(@RequestBody Map<String, String> body) {
        return searchAlbums(body.get("keyword"));
    }

    @PostMapping("/aggregation/search/searchAll")
    public SearchResultDto searchAll(@RequestBody Map<String, String> body) {
        SearchResultDto dto = new SearchResultDto();
        dto.albums = searchAlbums(body.get("keyword"));
        return dto;
    }

    @PostMapping("/aggregation/search/searchStar")
    public List<Object> searchStar(@RequestBody(required = false) Map<String, String> body) { return List.of(); }

    @PostMapping("/aggregation/search/searchSynonym")
    public List<String> searchSynonym(@RequestBody(required = false) Map<String, String> body) { return List.of(); }

    @PostMapping("/aggregation/search/searchTalk")
    public List<Object> searchTalk(@RequestBody(required = false) Map<String, String> body) { return List.of(); }

    @PostMapping("/aggregation/search/searchUser")
    public List<Object> searchUser(@RequestBody(required = false) Map<String, String> body) { return List.of(); }

    @PostMapping("/aggregation/search/v3/searchContent")
    public List<AlbumItemDto> searchContentV3(@RequestBody Map<String, String> body) {
        return searchAlbums(body.get("keyword"));
    }

    @PostMapping("/aggregation/search/v4/searchContent")
    public List<AlbumItemDto> searchContentV4(@RequestBody Map<String, String> body) {
        return searchAlbums(body.get("keyword"));
    }

    @PostMapping("/quint/search/v1/search")
    public List<AlbumItemDto> searchV1(@RequestBody Map<String, String> body) {
        return searchAlbums(body.get("keyword"));
    }

    @GetMapping("/quint/search/list")
    public List<AlbumItemDto> searchList(@RequestParam(required = false) String keyword) {
        return searchAlbums(keyword);
    }

    @GetMapping("/quint/search/hotRankClassify")
    public List<Object> hotRankClassify() { return List.of(); }

    @GetMapping("/quint/search/tag/list")
    public List<String> tagList() { return List.of(); }

    @PostMapping("/quint/search/v3/searchLeaderboard")
    public List<Object> searchLeaderboard() { return List.of(); }

    @PostMapping("/quint/search/v3/searchLenovo")
    public List<LenovoSuggestionDto> searchLenovo(@RequestBody(required = false) Map<String, String> body) { return List.of(); }

    @GetMapping("/cms/app/search/getConfigJump")
    public Map<String, Object> searchConfigJump() { return Map.of(); }

    @GetMapping("/cms/app/search/list/searchPage")
    public List<AlbumItemDto> cmsSearchPage(@RequestParam(required = false) String keyword) {
        return searchAlbums(keyword);
    }

    @PostMapping("/cms/app/search/tvLive/searchLenovo")
    public List<LenovoSuggestionDto> tvLiveSearchLenovo(@RequestBody(required = false) Map<String, String> body) { return List.of(); }

    private AlbumItemDto toDto(Album album) {
        return new AlbumItemDto(
                album.getContentId(), album.getTitle(), album.getCover(),
                album.getIntro(), album.getCategory(), album.getSubType());
    }
}
