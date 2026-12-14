package com.shortreel.controller;

import com.shortreel.dto.*;
import com.shortreel.model.SocialFollow.TargetType;
import com.shortreel.repository.SocialPostRepository;
import com.shortreel.service.SocialService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * The stateful subset of /quint/dynamic/*: publishing/reading posts,
 * comment add/delete/list, and follow/unfollow across the three target
 * types the real client distinguishes (user, group, "up"/uploader). Paths
 * and HTTP methods confirmed from the researched client's own Retrofit
 * interface. See SocialService for what is and isn't modeled.
 */
@RestController
@RequestMapping("/quint/dynamic")
public class DynamicSocialController {

    private final SocialService socialService;
    private final SocialPostRepository postRepository;

    public DynamicSocialController(SocialService socialService, SocialPostRepository postRepository) {
        this.socialService = socialService;
        this.postRepository = postRepository;
    }

    @PostMapping("/private/new/publish")
    public DynamicPostDto publish(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        return doPublish(userId, body);
    }

    @PostMapping("/private/new/publish/v2")
    public DynamicPostDto publishV2(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        return doPublish(userId, body);
    }

    @SuppressWarnings("unchecked")
    private DynamicPostDto doPublish(Long userId, Map<String, Object> body) {
        List<String> images = (List<String>) body.getOrDefault("imageUrls", List.of());
        Object groupIdRaw = body.get("groupId");
        Integer groupId = groupIdRaw == null ? null : ((Number) groupIdRaw).intValue();
        return socialService.publish(userId, (String) body.get("category"), groupId,
                String.valueOf(body.get("content")), images);
    }

    @GetMapping("/post/get")
    public DynamicPostDto getPost(@RequestParam Long dynamicId) {
        return socialService.getPost(dynamicId);
    }

    @GetMapping("/post/findByUserId")
    public List<DynamicPostDto> findByUserId(@RequestParam Long userId) {
        return socialService.postsByUser(userId);
    }

    @GetMapping("/private/post/findByPage")
    public List<DynamicPostDto> findByPage(@RequestParam(required = false) Long userId) {
        return userId == null ? List.of() : socialService.postsByUser(userId);
    }

    @GetMapping("/private/delete")
    public BaseEntryDto deletePost(@RequestParam Long dynamicId) {
        postRepository.deleteById(dynamicId);
        return BaseEntryDto.ok();
    }

    @PostMapping("/comment/add/v1")
    public CommentItemDto addComment(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        Object parentIdRaw = body.get("parentId");
        Long parentId = parentIdRaw == null ? null : ((Number) parentIdRaw).longValue();
        return socialService.addComment(userId, String.valueOf(body.get("targetId")), parentId,
                String.valueOf(body.get("content")));
    }

    @PostMapping("/comment/delete")
    public BaseEntryDto deleteComment(@RequestBody Map<String, Object> body) {
        socialService.deleteComment(((Number) body.get("commentId")).longValue());
        return BaseEntryDto.ok();
    }

    @GetMapping("/comment/page/v1")
    public List<CommentItemDto> commentPage(@RequestParam String targetId) {
        return socialService.commentsForTarget(targetId);
    }

    @GetMapping("/comment/getSubMoreList/v1")
    public List<CommentItemDto> subComments(@RequestParam Long commentId) {
        return socialService.subComments(commentId);
    }

    // Shares the real client's "/quint/dynamic/comment/{path}" template; see
    // UnimplementedEndpointController's registry note on the split GET/POST
    // entries. GET variant here = paginated comment list by an arbitrary
    // path segment, reusing the same targetId-keyed comment store.
    @GetMapping("/comment/{path}")
    public List<CommentItemDto> commentByPath(@PathVariable String path, @RequestParam(required = false) Long id) {
        return socialService.commentsForTarget(id == null ? path : String.valueOf(id));
    }

    // POST variant of the same "/quint/dynamic/comment/{path}" template —
    // real client uses it for a comment-notifications feed, which this
    // project has no notification system to back; returns an empty list.
    @PostMapping("/comment/{path}")
    public List<Object> commentNotifyByPath(@PathVariable String path, @RequestBody(required = false) Map<String, Object> body) {
        return List.of();
    }

    @PostMapping("/relation/follow")
    public BaseEntryDto followUser(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        socialService.follow(userId, TargetType.USER, ((Number) body.get("followUserId")).longValue());
        return BaseEntryDto.ok();
    }

    @PostMapping("/relation/follow/visit")
    public BaseEntryDto followVisit(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        socialService.follow(userId, TargetType.USER, ((Number) body.get("followUserId")).longValue());
        return BaseEntryDto.ok();
    }

    @GetMapping("/relation/getFanList")
    public List<Long> fanList(@RequestParam Long userId) {
        return socialService.fanList(TargetType.USER, userId);
    }

    @GetMapping("/relation/getFollowList")
    public List<Long> followList(@RequestParam Long userId) {
        return socialService.followList(userId, TargetType.USER);
    }

    @PostMapping("/relation/removeFans")
    public BaseEntryDto removeFan(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        Long fanId = ((Number) body.get("fanUserId")).longValue();
        socialService.unfollow(fanId, TargetType.USER, userId);
        return BaseEntryDto.ok();
    }

    @PostMapping("/relation/up/follow")
    public Boolean followUp(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        socialService.follow(userId, TargetType.UP, ((Number) body.get("upUserId")).longValue());
        return true;
    }

    @GetMapping("/relation/up/isFollow")
    public Boolean isFollowingUp(@RequestParam Long userId, @RequestParam Long upUserId) {
        return socialService.isFollowing(userId, TargetType.UP, upUserId);
    }

    @PostMapping("/relation/updateUnReadFan")
    public BaseEntryDto updateUnreadFan() {
        return BaseEntryDto.ok(); // placeholder — no unread-fan-count tracking built
    }

    @PostMapping("/group/follow")
    public BaseEntryDto followGroup(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        socialService.follow(userId, TargetType.GROUP, ((Number) body.get("followGroupId")).longValue());
        return BaseEntryDto.ok();
    }

    @GetMapping("/group/following/list")
    public List<Long> followingGroups(@RequestParam Long userId) {
        return socialService.followList(userId, TargetType.GROUP);
    }

    @GetMapping("/group/dynamic/liked")
    public List<Long> groupDynamicLiked(@RequestParam(required = false) Long userId) {
        return List.of(); // placeholder — no per-group like tracking built
    }
}
