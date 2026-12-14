package com.shortreel.model;

import jakarta.persistence.*;

@Entity
@Table(name = "episode", uniqueConstraints = @UniqueConstraint(columnNames = {"series_id", "episodeNumber"}))
public class Episode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "series_id", nullable = false)
    private Series series;

    private int episodeNumber;

    private int durationSeconds;

    /**
     * Internal storage key for the raw media object (e.g. an S3/Cloudflare Stream/Mux asset id).
     * This is NEVER returned to clients directly — only ever wrapped in a signed, expiring URL.
     */
    private String mediaAssetKey;

    // --- getters / setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Series getSeries() { return series; }
    public void setSeries(Series series) { this.series = series; }
    public int getEpisodeNumber() { return episodeNumber; }
    public void setEpisodeNumber(int episodeNumber) { this.episodeNumber = episodeNumber; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
    public String getMediaAssetKey() { return mediaAssetKey; }
    public void setMediaAssetKey(String mediaAssetKey) { this.mediaAssetKey = mediaAssetKey; }
}
