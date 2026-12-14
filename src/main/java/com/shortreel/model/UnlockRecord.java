package com.shortreel.model;

import jakarta.persistence.*;
import java.time.Instant;

/** One row per (user, episode) unlock — the "unlock ledger". Its presence IS the entitlement. */
@Entity
@Table(name = "unlock_record", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "episode_id"}))
public class UnlockRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "episode_id", nullable = false)
    private Episode episode;

    @Enumerated(EnumType.STRING)
    private UnlockMethod method; // COINS, AD, VIP, FREE

    private Instant unlockedAt = Instant.now();

    public enum UnlockMethod { COINS, AD, VIP, FREE }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public Episode getEpisode() { return episode; }
    public void setEpisode(Episode episode) { this.episode = episode; }
    public UnlockMethod getMethod() { return method; }
    public void setMethod(UnlockMethod method) { this.method = method; }
    public Instant getUnlockedAt() { return unlockedAt; }
    public void setUnlockedAt(Instant unlockedAt) { this.unlockedAt = unlockedAt; }
}
