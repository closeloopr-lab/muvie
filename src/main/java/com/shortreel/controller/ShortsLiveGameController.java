package com.shortreel.controller;

import com.shortreel.dto.BaseEntryDto;
import com.shortreel.model.UserSocialAction;
import com.shortreel.model.UserSocialAction.ActionType;
import com.shortreel.repository.UserSocialActionRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Covers /quint/shorts/*, /cms/app/shorts/*, /live/app/tv/channel/*,
 * /quint/star/homePage*, /quint/star/movies/searchList, and
 * /activity/game/app/home/*. Paths and HTTP methods confirmed from the
 * researched client's own Retrofit interface. doLike is a real, persisted
 * action (reuses UserSocialAction); everything else here is an honest
 * placeholder — this project has no separate shorts-content catalog, live
 * TV channel lineup, star-homepage profile system, or mini-game catalog,
 * so these return empty/neutral shapes rather than fabricated content.
 */
@RestController
public class ShortsLiveGameController {

    private final UserSocialActionRepository actionRepository;

    public ShortsLiveGameController(UserSocialActionRepository actionRepository) {
        this.actionRepository = actionRepository;
    }

    @PostMapping("/quint/shorts/doLike")
    public BaseEntryDto doLike(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        String shortsId = String.valueOf(body.get("shortsId"));
        var existing = actionRepository.findByAppUserIdAndActionTypeAndTargetId(userId, ActionType.SHORTS_LIKE, shortsId);
        if (existing.isPresent()) {
            actionRepository.delete(existing.get()); // toggle off
        } else {
            UserSocialAction action = new UserSocialAction();
            action.setAppUserId(userId);
            action.setActionType(ActionType.SHORTS_LIKE);
            action.setTargetId(shortsId);
            actionRepository.save(action);
        }
        return BaseEntryDto.ok();
    }

    @GetMapping("/quint/shorts/getShortsDetail")
    public Map<String, Object> shortsDetail(@RequestParam(required = false) String shortsId) { return Map.of(); }

    @PostMapping("/quint/shorts/batchGetShortsPlayInfo")
    public List<Object> batchShortsPlayInfo(@RequestBody(required = false) List<String> shortsIds) { return List.of(); }

    @GetMapping("/quint/shorts/feedTabs")
    public List<Object> shortsFeedTabs() { return List.of(); }

    @PostMapping("/quint/shorts/getNextShorts")
    public Map<String, Object> getNextShorts(@RequestBody(required = false) Map<String, Object> body) { return Map.of(); }

    @PostMapping("/quint/shorts/getShortsRecommendList")
    public List<Object> shortsRecommendList(@RequestBody(required = false) Map<String, Object> body) { return List.of(); }

    @PostMapping("/quint/shorts/modulesV2")
    public List<Object> shortsModulesV2(@RequestBody(required = false) Map<String, Object> body) { return List.of(); }

    @GetMapping("/quint/shorts/navigationBar")
    public List<Object> shortsNavigationBar() { return List.of(); }

    @GetMapping("/cms/app/shorts/blister")
    public Map<String, Object> shortsBlister() { return Map.of(); }

    @GetMapping("/cms/app/shorts/featuredPopup")
    public Map<String, Object> shortsFeaturedPopup() { return Map.of(); }

    @GetMapping("/cms/app/shorts/latestCreatedShorts")
    public List<Object> shortsLatestCreated() { return List.of(); }

    @GetMapping("/cms/app/shorts/series/info")
    public Map<String, Object> shortsSeriesInfo(@RequestParam(required = false) String contentId) { return Map.of(); }

    @PostMapping("/cms/app/shorts/share/link")
    public Map<String, Object> shortsShareLink(@RequestBody(required = false) Map<String, Object> body) {
        return Map.of("shareUrl", "https://this-project.example/share/placeholder");
    }

    @PostMapping("/cms/app/shorts/tagAggregateList")
    public List<Object> shortsTagAggregateList(@RequestBody(required = false) Map<String, Object> body) { return List.of(); }

    @PostMapping("/live/app/tv/channel/page")
    public List<Object> liveTvChannelPage(@RequestBody(required = false) Map<String, Object> body) { return List.of(); }

    @GetMapping("/live/app/tv/channel/type/list")
    public List<Object> liveTvChannelTypeList() { return List.of(); }

    @GetMapping("/quint/star/homePage")
    public Map<String, Object> starHomePage(@RequestParam(required = false) Long starId) { return Map.of(); }

    @GetMapping("/quint/star/homePage/content")
    public List<Object> starHomePageContent(@RequestParam(required = false) Long starId) { return List.of(); }

    @GetMapping("/quint/star/homePage/photos")
    public List<Object> starHomePagePhotos(@RequestParam(required = false) Long starId) { return List.of(); }

    @GetMapping("/quint/star/movies/searchList")
    public List<Object> starMoviesSearchList(@RequestParam(required = false) Long starId) { return List.of(); }

    @GetMapping("/activity/game/app/home/getHome")
    public Map<String, Object> gameHome() { return Map.of(); }

    @GetMapping("/activity/game/app/home/list/miniGames")
    public List<Object> miniGamesList() { return List.of(); }

    @GetMapping("/activity/game/app/home/list/mobileGames")
    public List<Object> mobileGamesList() { return List.of(); }

    @GetMapping("/activity/game/app/home/navigationBar")
    public List<Object> gameNavigationBar() { return List.of(); }
}
