package com.shortreel.controller;

import com.shortreel.dto.BaseEntryDto;
import com.shortreel.model.UserSocialAction;
import com.shortreel.model.UserSocialAction.ActionType;
import com.shortreel.repository.UserSocialActionRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * All paths and HTTP methods confirmed from the researched client's own
 * Retrofit interface — note add is PUT and remove is DELETE (the one
 * PUT/DELETE pair found in the whole interface; everything else in this
 * app is GET or POST).
 */
@RestController
@RequestMapping("/user/behavior/app/watchLater")
public class WatchLaterController {

    private final UserSocialActionRepository actionRepository;

    public WatchLaterController(UserSocialActionRepository actionRepository) {
        this.actionRepository = actionRepository;
    }

    @PutMapping("/add")
    public BaseEntryDto add(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        String contentId = String.valueOf(body.get("contentId"));
        UserSocialAction action = actionRepository
                .findByAppUserIdAndActionTypeAndTargetId(userId, ActionType.WATCH_LATER, contentId)
                .orElseGet(UserSocialAction::new);
        action.setAppUserId(userId);
        action.setActionType(ActionType.WATCH_LATER);
        action.setTargetId(contentId);
        actionRepository.save(action);
        return BaseEntryDto.ok();
    }

    @DeleteMapping("/remove")
    public BaseEntryDto remove(@RequestParam String contentId, @RequestParam Long userId) {
        actionRepository.deleteByAppUserIdAndActionTypeAndTargetId(userId, ActionType.WATCH_LATER, contentId);
        return BaseEntryDto.ok();
    }

    @GetMapping("/count")
    public Integer count(@RequestParam Long userId) {
        return (int) actionRepository.countByAppUserIdAndActionType(userId, ActionType.WATCH_LATER);
    }

    @GetMapping("/list")
    public List<String> list(@RequestParam Long userId) {
        return actionRepository.findByAppUserIdAndActionType(userId, ActionType.WATCH_LATER)
                .stream().map(UserSocialAction::getTargetId).toList();
    }

    @GetMapping("/watched")
    public List<String> watched(@RequestParam Long userId) {
        // Real endpoint distinguishes "watched since adding to watch-later"
        // from the full list; this project has no separate watched-flag yet.
        return List.of();
    }
}
