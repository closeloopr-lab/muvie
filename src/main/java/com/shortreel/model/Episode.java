package com.shortreel.model;

import jakarta.persistence.*;

/**
 * One episode within an Album. Field names track the real wire contract
 * (see MoviePlayInfoDto / UnlockPaidVideoRequestDto) — mediaAssetKey is our
 * own storage addressing, never sent to a client directly (VideoTokenService
 * turns it into a short-lived signed URL first).
 */
@Entity
@Table(name = "episode")
public class Episode {

    @Id
    private String episodeId;

    @ManyToOne
    @JoinColumn(name = "content_id")
    private Album album;

    private String name;
    private Integer sequenceNumber;
    private String mediaAssetKey; // internal storage key, not exposed directly
    private Long totalDuration;
    private Integer movieEpisodeOpeningTime;
    private Integer movieEpisodeEndingTime;
    private String coverHorizontalUrl;

    /** Whether this episode requires payment/VIP/coins to unlock. */
    private boolean paid = false;

    /** Placeholder price in whatever unit UnlockPaidVideoRequestDto.price represents (coins, cents — undetermined). */
    private long price = 0;

    public String getEpisodeId() { return episodeId; }
    public void setEpisodeId(String episodeId) { this.episodeId = episodeId; }
    public Album getAlbum() { return album; }
    public void setAlbum(Album album) { this.album = album; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getSequenceNumber() { return sequenceNumber; }
    public void setSequenceNumber(Integer sequenceNumber) { this.sequenceNumber = sequenceNumber; }
    public String getMediaAssetKey() { return mediaAssetKey; }
    public void setMediaAssetKey(String mediaAssetKey) { this.mediaAssetKey = mediaAssetKey; }
    public Long getTotalDuration() { return totalDuration; }
    public void setTotalDuration(Long totalDuration) { this.totalDuration = totalDuration; }
    public Integer getMovieEpisodeOpeningTime() { return movieEpisodeOpeningTime; }
    public void setMovieEpisodeOpeningTime(Integer movieEpisodeOpeningTime) { this.movieEpisodeOpeningTime = movieEpisodeOpeningTime; }
    public Integer getMovieEpisodeEndingTime() { return movieEpisodeEndingTime; }
    public void setMovieEpisodeEndingTime(Integer movieEpisodeEndingTime) { this.movieEpisodeEndingTime = movieEpisodeEndingTime; }
    public String getCoverHorizontalUrl() { return coverHorizontalUrl; }
    public void setCoverHorizontalUrl(String coverHorizontalUrl) { this.coverHorizontalUrl = coverHorizontalUrl; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }
}
