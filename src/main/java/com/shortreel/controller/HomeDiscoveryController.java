package com.shortreel.controller;

import com.shortreel.dto.AlbumItemDto;
import com.shortreel.model.Album;
import com.shortreel.model.ContentStatus;
import com.shortreel.repository.AlbumRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Covers the remaining home-feed/recommendation/navigation endpoints:
 * /quint/album/{home/config,home/module,home/upInfo,recommend,
 * recommendByRanking,search/recommend}, /quint/homePage/*,
 * /quint/movieDrama/*, /quint/recommendRanking/*, and the /cms/app/*
 * equivalents. Paths and HTTP methods confirmed from the researched
 * client's own Retrofit interface. getHome/recommend endpoints reuse the
 * real catalog (AlbumRepository); navigation bars, home-page module
 * layout config, "movieDrama" detail, and ranking lists are honest
 * placeholders — the real client's home feed is far richer (ranked
 * modules, per-user recommendations) than this project models.
 */
@RestController
public class HomeDiscoveryController {

    private final AlbumRepository albumRepository;

    public HomeDiscoveryController(AlbumRepository albumRepository) {
        this.albumRepository = albumRepository;
    }

    // PUBLISHED only — DRAFT/ARCHIVED albums never reach a client.
    private List<AlbumItemDto> allAlbums() {
        return albumRepository.findByStatus(ContentStatus.PUBLISHED).stream().map(this::toDto).toList();
    }

    @GetMapping("/quint/homePage/getHome")
    public List<AlbumItemDto> homePageGetHome() { return allAlbums(); }

    @GetMapping("/quint/homePage/navigationBar")
    public List<Object> homePageNavigationBar() { return List.of(); }

    @GetMapping("/quint/homePage/unreadQty")
    public Integer homePageUnreadQty() { return 0; }

    @GetMapping("/quint/album/recommend")
    public List<AlbumItemDto> albumRecommend() { return allAlbums(); }

    @GetMapping("/quint/album/recommendByRanking")
    public List<AlbumItemDto> albumRecommendByRanking() { return allAlbums(); }

    @GetMapping("/quint/album/search/recommend")
    public List<AlbumItemDto> albumSearchRecommend() { return allAlbums(); }

    @GetMapping("/quint/album/home/config")
    public Map<String, Object> albumHomeConfig() { return Map.of(); }

    @GetMapping("/quint/album/home/module")
    public List<Object> albumHomeModule() { return List.of(); }

    @GetMapping("/quint/album/home/upInfo")
    public Map<String, Object> albumHomeUpInfo() { return Map.of(); }

    @GetMapping("/quint/movieDrama/get")
    public Optional<AlbumItemDto> movieDramaGet(@RequestParam(required = false) String contentId) {
        if (contentId == null) return Optional.empty();
        return albumRepository.findById(contentId)
                .filter(a -> a.getStatus() == ContentStatus.PUBLISHED)
                .map(this::toDto);
    }

    @GetMapping("/quint/movieDrama/getMovieDramaPartAttr")
    public Map<String, Object> movieDramaPartAttr() { return Map.of(); }

    @GetMapping("/quint/movieDrama/getRelatedVideo")
    public List<AlbumItemDto> movieDramaRelatedVideo() { return List.of(); }

    @PostMapping("/quint/recommendRanking/more/v3")
    public List<AlbumItemDto> recommendRankingMore() { return allAlbums(); }

    @GetMapping("/quint/recommendRanking/navigationBar")
    public List<Object> recommendRankingNavigationBar() { return List.of(); }

    @GetMapping("/quint/recommendRanking/shorts/getRecommendList")
    public List<Object> recommendRankingShorts() { return List.of(); }

    @GetMapping("/cms/app/homePage/recommendContent/page")
    public List<AlbumItemDto> cmsHomePageRecommendContent() { return allAlbums(); }

    @GetMapping("/cms/app/homepage/recommend")
    public List<AlbumItemDto> cmsHomepageRecommend() { return allAlbums(); }

    @GetMapping("/cms/app/recommendRanking/short/navigationBar")
    public List<Object> cmsRecommendRankingNavigationBar() { return List.of(); }

    @GetMapping("/cms/app/group/detailByStarId")
    public Map<String, Object> cmsGroupDetailByStarId(@RequestParam(required = false) Long starId) { return Map.of(); }

    private AlbumItemDto toDto(Album album) {
        return new AlbumItemDto(
                album.getContentId(), album.getTitle(), album.getCover(),
                album.getIntro(), album.getCategory(), album.getSubType());
    }
}
