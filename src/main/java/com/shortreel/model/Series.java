package com.shortreel.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "series")
public class Series {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String category;      // billionaire / werewolf / revenge / fantasy / time-travel ...

    @Column(length = 2000)
    private String description;

    private String coverImageUrl;

    private String tag;           // HOT / NEW / null

    /** Number of episodes watchable without unlocking. */
    private int freeEpisodeCount = 3;

    private long viewCount = 0;

    @OneToMany(mappedBy = "series", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Episode> episodes = new ArrayList<>();

    // --- getters / setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public int getFreeEpisodeCount() { return freeEpisodeCount; }
    public void setFreeEpisodeCount(int freeEpisodeCount) { this.freeEpisodeCount = freeEpisodeCount; }
    public long getViewCount() { return viewCount; }
    public void setViewCount(long viewCount) { this.viewCount = viewCount; }
    public List<Episode> getEpisodes() { return episodes; }
    public void setEpisodes(List<Episode> episodes) { this.episodes = episodes; }
}
