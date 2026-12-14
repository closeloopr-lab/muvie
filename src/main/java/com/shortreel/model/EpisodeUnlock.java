package com.shortreel.model;

import jakarta.persistence.*;

import java.time.Instant;

/** Records that a given user has unlocked a given episode, and how. */
@Entity
@Table(name = "episode_unlock", uniqueConstraints = @UniqueConstraint(columnNames = {"app_user_id", "episode_id"}))
public class EpisodeUnlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "app_user_id")
    private AppUser appUser;

    @Column(name = "episode_id", nullable = false)
    private String episodeId;

    /** Mirrors UnlockPaidVideoRequestDto.paidType — see that class for the inferred-meaning caveat. */
    private int paidType;

    private Instant unlockedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public AppUser getAppUser() { return appUser; }
    public void setAppUser(AppUser appUser) { this.appUser = appUser; }
    public String getEpisodeId() { return episodeId; }
    public void setEpisodeId(String episodeId) { this.episodeId = episodeId; }
    public int getPaidType() { return paidType; }
    public void setPaidType(int paidType) { this.paidType = paidType; }
    public Instant getUnlockedAt() { return unlockedAt; }
    public void setUnlockedAt(Instant unlockedAt) { this.unlockedAt = unlockedAt; }
}
