package com.shortreel.model;

import jakarta.persistence.*;
import java.time.Instant;

/** Backs /quint/dynamic/comment/* and /quint/dynamic/talk/getComment*. Field names simplified from the real client's CommentItemBean.java. */
@Entity
@Table(name = "social_comment")
public class SocialComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long appUserId;

    @Column(nullable = false)
    private String targetId; // postId/path this comment is attached to

    private Long parentId; // null for a top-level comment, else the parent comment's id

    @Column(length = 2000)
    private String content;

    private long likeCount = 0;
    private boolean deleted = false;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }
    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public long getLikeCount() { return likeCount; }
    public void setLikeCount(long likeCount) { this.likeCount = likeCount; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
