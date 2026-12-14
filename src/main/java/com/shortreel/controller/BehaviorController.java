package com.shortreel.controller;

import com.shortreel.dto.*;
import com.shortreel.model.UserPlaylist;
import com.shortreel.model.UserSocialAction;
import com.shortreel.model.UserSocialAction.ActionType;
import com.shortreel.repository.UserPlaylistRepository;
import com.shortreel.repository.UserSocialActionRepository;
import com.shortreel.repository.WatchHistoryRepository;
import com.shortreel.service.WatchHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * The remaining 42 /quint/behavior/app/* endpoints not covered by
 * WatchHistoryController. Paths and HTTP methods confirmed from the
 * researched client's own Retrofit interface. Playlists ("album"
 * collect/content CRUD), favorites, want-watch, and reserve are real,
 * persisted features of this project's own design (no real schema for
 * them was ever observed beyond the endpoint list itself). Ad-gating,
 * feedback, floating-window/start-screen config, and UGC submission are
 * honest placeholders — no ad-experiment system, moderation queue, or
 * config catalog exists here to back them with real behavior.
 */
@RestController
@RequestMapping("/quint/behavior/app")
public class BehaviorController {

    private final UserSocialActionRepository actionRepository;
    private final UserPlaylistRepository playlistRepository;
    private final WatchHistoryRepository watchHistoryRepository;
    private final WatchHistoryService watchHistoryService;

    public BehaviorController(UserSocialActionRepository actionRepository,
                               UserPlaylistRepository playlistRepository,
                               WatchHistoryRepository watchHistoryRepository,
                               WatchHistoryService watchHistoryService) {
        this.actionRepository = actionRepository;
        this.playlistRepository = playlistRepository;
        this.watchHistoryRepository = watchHistoryRepository;
        this.watchHistoryService = watchHistoryService;
    }

    // --- watch history variants not already covered ---

    @PostMapping("/addShortWatchHistory")
    public BaseEntryDto addShortWatchHistory(@RequestParam Long userId, @RequestBody AddWatchHistoryItemDto item) {
        watchHistoryService.addBatch(userId, List.of(item));
        return BaseEntryDto.ok();
    }

    @PostMapping("/delBatchWatchHistory")
    public BaseEntryDto delBatchWatchHistory(@RequestParam Long userId, @RequestBody List<String> contentIds) {
        watchHistoryRepository.findByAppUserIdAndContentIdIn(userId, contentIds)
                .forEach(watchHistoryRepository::delete);
        return BaseEntryDto.ok();
    }

    @GetMapping("/findBatchWatchHistory/v2")
    public List<?> findBatchWatchHistoryV2(@RequestParam Long userId) {
        return watchHistoryService.findAll(userId);
    }

    @PostMapping("/aggregate/list")
    public List<Object> aggregateList(@RequestBody(required = false) Map<String, Object> body) {
        return List.of(); // placeholder — unclear real purpose beyond the path name; no aggregation pipeline built
    }

    // --- "album" = user playlist CRUD ---

    @PostMapping("/album/save")
    public PlaylistDto saveAlbum(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        UserPlaylist playlist = new UserPlaylist();
        playlist.setAppUserId(userId);
        playlist.setName(String.valueOf(body.getOrDefault("name", "My Playlist")));
        playlist = playlistRepository.save(playlist);
        return toDto(playlist);
    }

    @PostMapping("/album/delete")
    public BaseEntryDto deleteAlbum(@RequestBody Map<String, Object> body) {
        playlistRepository.deleteById(((Number) body.get("albumId")).longValue());
        return BaseEntryDto.ok();
    }

    @GetMapping("/album/detail")
    public PlaylistDto albumDetail(@RequestParam Long albumId) {
        return toDto(playlistRepository.findById(albumId)
                .orElseThrow(() -> new NoSuchElementException("unknown albumId")));
    }

    @GetMapping("/album/checkboxList")
    public List<PlaylistDto> albumCheckboxList(@RequestParam Long userId) {
        return playlistRepository.findByAppUserId(userId).stream().map(this::toDto).toList();
    }

    @PostMapping("/album/clearInvalid")
    public BaseEntryDto clearInvalidAlbums(@RequestParam Long userId) {
        return BaseEntryDto.ok(); // placeholder — no invalid-content detection built
    }

    @PostMapping("/album/collect/save")
    public PlaylistDto collectSave(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        return saveAlbum(userId, body);
    }

    @PostMapping("/album/collect/list")
    public List<PlaylistDto> collectList(@RequestParam Long userId) {
        return albumCheckboxList(userId);
    }

    @GetMapping("/album/collect/page")
    public List<PlaylistDto> collectPage(@RequestParam Long userId) {
        return albumCheckboxList(userId);
    }

    @PostMapping("/album/content/save")
    public PlaylistDto addContent(@RequestParam Long albumId, @RequestBody Map<String, Object> body) {
        UserPlaylist playlist = playlistRepository.findById(albumId)
                .orElseThrow(() -> new NoSuchElementException("unknown albumId"));
        playlist.getContentIds().add(String.valueOf(body.get("contentId")));
        playlist = playlistRepository.save(playlist);
        return toDto(playlist);
    }

    @PostMapping("/album/content/delete")
    public PlaylistDto removeContent(@RequestParam Long albumId, @RequestBody Map<String, Object> body) {
        UserPlaylist playlist = playlistRepository.findById(albumId)
                .orElseThrow(() -> new NoSuchElementException("unknown albumId"));
        playlist.getContentIds().remove(String.valueOf(body.get("contentId")));
        playlist = playlistRepository.save(playlist);
        return toDto(playlist);
    }

    @GetMapping("/album/content/page")
    public List<String> contentPage(@RequestParam Long albumId) {
        return playlistRepository.findById(albumId).map(UserPlaylist::getContentIds).orElse(List.of());
    }

    @GetMapping("/album/content/page/v2")
    public List<String> contentPageV2(@RequestParam Long albumId) {
        return contentPage(albumId);
    }

    @GetMapping("/album/{pageType}")
    public List<PlaylistDto> albumByPageType(@PathVariable String pageType, @RequestParam Long userId) {
        return albumCheckboxList(userId);
    }

    // --- favorites ---

    @PostMapping("/favorites/add")
    public BaseEntryDto addFavorite(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        recordAction(userId, ActionType.FAVORITE, String.valueOf(body.get("contentId")));
        return BaseEntryDto.ok();
    }

    @PostMapping("/favorites/delete")
    public BaseEntryDto removeFavorite(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        actionRepository.deleteByAppUserIdAndActionTypeAndTargetId(userId, ActionType.FAVORITE, String.valueOf(body.get("contentId")));
        return BaseEntryDto.ok();
    }

    // --- want-watch / wish list (same underlying action type: the real
    // app appears to have renamed this feature from "wantWatch" to "wish"
    // across versions while keeping both path families live) ---

    @PostMapping("/wantWatch/add")
    public BaseEntryDto wantWatchAdd(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        recordAction(userId, ActionType.WANT_WATCH, String.valueOf(body.get("contentId")));
        return BaseEntryDto.ok();
    }

    @GetMapping("/wantWatch/list")
    public List<String> wantWatchList(@RequestParam Long userId) {
        return actionRepository.findByAppUserIdAndActionType(userId, ActionType.WANT_WATCH)
                .stream().map(UserSocialAction::getTargetId).toList();
    }

    @GetMapping("/wantWatch/wish/cancel")
    public BaseEntryDto wishCancel(@RequestParam Long userId, @RequestParam String contentId) {
        actionRepository.deleteByAppUserIdAndActionTypeAndTargetId(userId, ActionType.WANT_WATCH, contentId);
        return BaseEntryDto.ok();
    }

    @GetMapping("/wantWatch/wish/list")
    public List<String> wishList(@RequestParam Long userId) {
        return wantWatchList(userId);
    }

    @PostMapping("/wantWatch/wish/list/batchDel")
    public BaseEntryDto wishBatchDelete(@RequestParam Long userId, @RequestBody List<String> contentIds) {
        contentIds.forEach(id -> actionRepository.deleteByAppUserIdAndActionTypeAndTargetId(userId, ActionType.WANT_WATCH, id));
        return BaseEntryDto.ok();
    }

    // --- reserve (notify-on-release) ---

    @PostMapping("/reserve/operation")
    public BaseEntryDto reserveOperation(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        recordAction(userId, ActionType.RESERVE, String.valueOf(body.get("contentId")));
        return BaseEntryDto.ok();
    }

    @PostMapping("/reserve/cancelBatch")
    public BaseEntryDto reserveCancelBatch(@RequestParam Long userId, @RequestBody List<String> contentIds) {
        contentIds.forEach(id -> actionRepository.deleteByAppUserIdAndActionTypeAndTargetId(userId, ActionType.RESERVE, id));
        return BaseEntryDto.ok();
    }

    @GetMapping("/reserve/reserveList")
    public List<String> reserveList(@RequestParam Long userId) {
        return actionRepository.findByAppUserIdAndActionType(userId, ActionType.RESERVE)
                .stream().map(UserSocialAction::getTargetId).toList();
    }

    @GetMapping("/reserve/reserveList/v2")
    public List<String> reserveListV2(@RequestParam Long userId) {
        return reserveList(userId);
    }

    @GetMapping("/reserve/status")
    public ReserveStatusDto reserveStatus(@RequestParam Long userId, @RequestParam String contentId) {
        ReserveStatusDto dto = new ReserveStatusDto();
        dto.targetId = contentId;
        dto.reserved = actionRepository.findByAppUserIdAndActionTypeAndTargetId(userId, ActionType.RESERVE, contentId).isPresent();
        return dto;
    }

    // --- episode ad-gating (placeholder — no ad-experiment system) ---

    @GetMapping("/episode/ad/isGray")
    public EpisodeAdGateDto episodeAdIsGray() {
        EpisodeAdGateDto dto = new EpisodeAdGateDto();
        dto.gray = false;
        dto.adRequired = false;
        return dto;
    }

    @GetMapping("/episode/ad/query")
    public EpisodeAdGateDto episodeAdQuery(@RequestParam(required = false) String episodeId) {
        return episodeAdIsGray();
    }

    @PostMapping("/episode/ad/save")
    public BaseEntryDto episodeAdSave(@RequestBody(required = false) Map<String, Object> body) {
        return BaseEntryDto.ok();
    }

    // --- feedback / appeal / ugc (placeholder acks — no moderation queue) ---

    @PostMapping("/feedback/report/user/v1")
    public BaseEntryDto feedbackReportUser(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @PostMapping("/feedback/report/video")
    public BaseEntryDto feedbackReportVideo(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @PostMapping("/feedback/v2/subtitle/add")
    public BaseEntryDto feedbackSubtitleAdd(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @PostMapping("/appeal/save")
    public BaseEntryDto appealSave(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @GetMapping("/appeal/applying/{type}")
    public List<Object> appealApplying(@PathVariable String type) { return List.of(); }

    @PostMapping("/ugc/movie")
    public BaseEntryDto ugcMovie(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @PostMapping("/ugc/series")
    public BaseEntryDto ugcSeries(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    // --- floating window / start screen config (placeholder) ---

    @GetMapping("/floatingWindow/get")
    public Map<String, Object> floatingWindow() { return Map.of("show", false); }

    @GetMapping("/floatingWindow/shorts/get")
    public Map<String, Object> floatingWindowShorts() { return Map.of("show", false); }

    @GetMapping("/startScreen/get")
    public Map<String, Object> startScreen() { return Map.of(); }

    private void recordAction(Long userId, ActionType type, String targetId) {
        UserSocialAction action = actionRepository.findByAppUserIdAndActionTypeAndTargetId(userId, type, targetId)
                .orElseGet(UserSocialAction::new);
        action.setAppUserId(userId);
        action.setActionType(type);
        action.setTargetId(targetId);
        actionRepository.save(action);
    }

    private PlaylistDto toDto(UserPlaylist p) {
        PlaylistDto dto = new PlaylistDto();
        dto.id = p.getId();
        dto.appUserId = p.getAppUserId();
        dto.name = p.getName();
        dto.contentIds = p.getContentIds();
        return dto;
    }
}
