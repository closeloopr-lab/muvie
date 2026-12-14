package com.shortreel.model;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Backs /quint/dynamic/relation/follow (user->user), /quint/dynamic/group/follow
 * (user->group), and /quint/dynamic/relation/up/follow (user->uploader/"up").
 * Field names simplified from the real client's FollowRelation.java /
 * ActorGroupFollowBean.java (both are just {targetId, type} on the wire).
 */
@Entity
@Table(name = "social_follow", uniqueConstraints = @UniqueConstraint(columnNames = {"followerId", "targetType", "targetId"}))
public class SocialFollow {

    public enum TargetType { USER, GROUP, UP }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long followerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TargetType targetType;

    @Column(nullable = false)
    private Long targetId;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getFollowerId() { return followerId; }
    public void setFollowerId(Long followerId) { this.followerId = followerId; }
    public TargetType getTargetType() { return targetType; }
    public void setTargetType(TargetType targetType) { this.targetType = targetType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
