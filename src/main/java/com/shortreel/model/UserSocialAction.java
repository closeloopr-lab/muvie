package com.shortreel.model;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * This project's own generic model backing the many small social/behavior
 * endpoints (watch-later, tv-live favorites, star voting, star sign-in)
 * that the real client exposes as separate REST paths but which all reduce
 * to "a user did X to a target, optionally with a magnitude/count". Using
 * one table with an actionType discriminator instead of a table per
 * feature keeps this tractable across ~300 endpoints; a production system
 * would likely split these back out once real usage patterns are known.
 */
@Entity
@Table(name = "user_social_action",
        uniqueConstraints = @UniqueConstraint(columnNames = {"appUserId", "actionType", "targetId"}))
public class UserSocialAction {

    public enum ActionType {
        WATCH_LATER, TV_LIVE_FAVORITE, STAR_VOTE, STAR_SIGNIN,
        FAVORITE, WANT_WATCH, RESERVE, SHORTS_LIKE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long appUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionType actionType;

    @Column(nullable = false)
    private String targetId;

    private Long magnitude = 0L; // e.g. accumulated vote points for STAR_VOTE

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }
    public ActionType getActionType() { return actionType; }
    public void setActionType(ActionType actionType) { this.actionType = actionType; }
    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }
    public Long getMagnitude() { return magnitude; }
    public void setMagnitude(Long magnitude) { this.magnitude = magnitude; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
