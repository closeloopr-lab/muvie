package com.shortreel.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Backs /quint/behavior/app/album/* ("album" here means a user-created
 * collection/playlist, not a content catalog entry — unfortunate name
 * collision with the catalog's own Album entity, but that's the real
 * client's own naming). This project's own design: no real schema for
 * this feature was observed beyond the endpoint list.
 */
@Entity
@Table(name = "user_playlist")
public class UserPlaylist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long appUserId;

    private String name;

    @ElementCollection
    @CollectionTable(name = "user_playlist_item", joinColumns = @JoinColumn(name = "playlist_id"))
    @Column(name = "content_id")
    private List<String> contentIds = new ArrayList<>();

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<String> getContentIds() { return contentIds; }
    public void setContentIds(List<String> contentIds) { this.contentIds = contentIds; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
