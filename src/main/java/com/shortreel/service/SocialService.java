package com.shortreel.service;

import com.shortreel.dto.CommentItemDto;
import com.shortreel.dto.DynamicPostDto;
import com.shortreel.model.SocialComment;
import com.shortreel.model.SocialFollow;
import com.shortreel.model.SocialFollow.TargetType;
import com.shortreel.model.SocialPost;
import com.shortreel.repository.SocialCommentRepository;
import com.shortreel.repository.SocialFollowRepository;
import com.shortreel.repository.SocialPostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * Backs the real, stateful part of /quint/dynamic/*: publishing/reading
 * posts, adding/deleting/listing comments, and follow/unfollow across the
 * three follow target types the real client distinguishes (user, group,
 * "up"/uploader). Everything here is this project's own design — we only
 * ever saw the client's request/response shapes for these, never the real
 * server's feed-ranking, moderation, or notification internals.
 */
@Service
public class SocialService {

    private final SocialPostRepository postRepository;
    private final SocialCommentRepository commentRepository;
    private final SocialFollowRepository followRepository;

    public SocialService(SocialPostRepository postRepository,
                          SocialCommentRepository commentRepository,
                          SocialFollowRepository followRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.followRepository = followRepository;
    }

    @Transactional
    public DynamicPostDto publish(Long appUserId, String category, Integer groupId, String content, List<String> imageUrls) {
        SocialPost post = new SocialPost();
        post.setAppUserId(appUserId);
        post.setCategory(category);
        post.setGroupId(groupId);
        post.setContent(content);
        post.setImageUrlsCsv(imageUrls == null ? null : String.join(",", imageUrls));
        post = postRepository.save(post);
        return toDto(post);
    }

    public DynamicPostDto getPost(Long postId) {
        SocialPost post = postRepository.findById(postId)
                .orElseThrow(() -> new NoSuchElementException("unknown dynamicId"));
        return toDto(post);
    }

    public List<DynamicPostDto> postsByUser(Long appUserId) {
        return postRepository.findByAppUserIdOrderByCreatedAtDesc(appUserId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public CommentItemDto addComment(Long appUserId, String targetId, Long parentId, String content) {
        SocialComment comment = new SocialComment();
        comment.setAppUserId(appUserId);
        comment.setTargetId(targetId);
        comment.setParentId(parentId);
        comment.setContent(content);
        comment = commentRepository.save(comment);
        return toDto(comment);
    }

    @Transactional
    public void deleteComment(Long commentId) {
        commentRepository.findById(commentId).ifPresent(c -> {
            c.setDeleted(true);
            commentRepository.save(c);
        });
    }

    public List<CommentItemDto> commentsForTarget(String targetId) {
        return commentRepository.findByTargetIdAndDeletedFalseOrderByCreatedAtDesc(targetId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<CommentItemDto> subComments(Long parentId) {
        return commentRepository.findByParentIdAndDeletedFalseOrderByCreatedAtAsc(parentId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public void follow(Long followerId, TargetType type, Long targetId) {
        followRepository.findByFollowerIdAndTargetTypeAndTargetId(followerId, type, targetId)
                .orElseGet(() -> {
                    SocialFollow f = new SocialFollow();
                    f.setFollowerId(followerId);
                    f.setTargetType(type);
                    f.setTargetId(targetId);
                    return followRepository.save(f);
                });
    }

    @Transactional
    public void unfollow(Long followerId, TargetType type, Long targetId) {
        followRepository.deleteByFollowerIdAndTargetTypeAndTargetId(followerId, type, targetId);
    }

    public boolean isFollowing(Long followerId, TargetType type, Long targetId) {
        return followRepository.findByFollowerIdAndTargetTypeAndTargetId(followerId, type, targetId).isPresent();
    }

    public List<Long> followList(Long followerId, TargetType type) {
        return followRepository.findByFollowerIdAndTargetType(followerId, type)
                .stream().map(SocialFollow::getTargetId).collect(Collectors.toList());
    }

    public List<Long> fanList(TargetType type, Long targetId) {
        return followRepository.findByTargetTypeAndTargetId(type, targetId)
                .stream().map(SocialFollow::getFollowerId).collect(Collectors.toList());
    }

    private DynamicPostDto toDto(SocialPost post) {
        DynamicPostDto dto = new DynamicPostDto();
        dto.id = post.getId();
        dto.appUserId = post.getAppUserId();
        dto.category = post.getCategory();
        dto.groupId = post.getGroupId();
        dto.content = post.getContent();
        dto.imageUrls = post.getImageUrlsCsv() == null ? List.of() : List.of(post.getImageUrlsCsv().split(","));
        dto.likeCount = post.getLikeCount();
        dto.createTime = post.getCreatedAt().toEpochMilli();
        return dto;
    }

    private CommentItemDto toDto(SocialComment c) {
        CommentItemDto dto = new CommentItemDto();
        dto.id = c.getId();
        dto.content = c.getContent();
        dto.fromUserId = c.getAppUserId() == null ? null : c.getAppUserId().intValue();
        dto.createTime = c.getCreatedAt().toEpochMilli();
        dto.likeNum = (int) c.getLikeCount();
        dto.deleted = c.isDeleted();
        return dto;
    }
}
