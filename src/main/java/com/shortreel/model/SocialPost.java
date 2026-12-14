package com.shortreel.model;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Backs /quint/dynamic/private/new/publish(/v2) and the various post-read
 * endpoints. Field names simplified from the real client's
 * module_up/model/PublishDynamicRequest.java (real POJO also carries
 * filmContents/postVoteInfo/voiceDuration/sourceType — left out here as
 * this project has no film-clip or in-post-poll features to back them).
 */
@Entity
@Table(name = "social_post")
public class SocialPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long appUserId;

    private String category;
    private Integer groupId;

    @Column(length = 4000)
    private String content;

    @Column(length = 2000)
    private String imageUrlsCsv;

    private long likeCount = 0;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getGroupId() { return groupId; }
    public void setGroupId(Integer groupId) { this.groupId = groupId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getImageUrlsCsv() { return imageUrlsCsv; }
    public void setImageUrlsCsv(String imageUrlsCsv) { this.imageUrlsCsv = imageUrlsCsv; }
    public long getLikeCount() { return likeCount; }
    public void setLikeCount(long likeCount) { this.likeCount = likeCount; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
