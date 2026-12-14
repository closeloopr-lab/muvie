package com.shortreel.model;

import jakarta.persistence.*;

/**
 * Field names mirror the real client's module_base/beans/AddWatchHistoryItemData.java
 * and module_base/beans/MovieHistory.java (constructor-parameter order and
 * field names read directly from the decompiled tree, not invented).
 */
@Entity
@Table(name = "watch_history_entry", uniqueConstraints = @UniqueConstraint(columnNames = {"appUserId", "contentId"}))
public class WatchHistoryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long appUserId;

    @Column(nullable = false)
    private String contentId;

    private Long contentEpisodeId;
    private Integer episodeNo;
    private Integer category;
    private String subType;
    private String dramaType;
    private String seriesName;
    private Integer progress;
    private Integer playTime;
    private Integer totalDuration;
    private Long timestamp;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }
    public String getContentId() { return contentId; }
    public void setContentId(String contentId) { this.contentId = contentId; }
    public Long getContentEpisodeId() { return contentEpisodeId; }
    public void setContentEpisodeId(Long contentEpisodeId) { this.contentEpisodeId = contentEpisodeId; }
    public Integer getEpisodeNo() { return episodeNo; }
    public void setEpisodeNo(Integer episodeNo) { this.episodeNo = episodeNo; }
    public Integer getCategory() { return category; }
    public void setCategory(Integer category) { this.category = category; }
    public String getSubType() { return subType; }
    public void setSubType(String subType) { this.subType = subType; }
    public String getDramaType() { return dramaType; }
    public void setDramaType(String dramaType) { this.dramaType = dramaType; }
    public String getSeriesName() { return seriesName; }
    public void setSeriesName(String seriesName) { this.seriesName = seriesName; }
    public Integer getProgress() { return progress; }
    public void setProgress(Integer progress) { this.progress = progress; }
    public Integer getPlayTime() { return playTime; }
    public void setPlayTime(Integer playTime) { this.playTime = playTime; }
    public Integer getTotalDuration() { return totalDuration; }
    public void setTotalDuration(Integer totalDuration) { this.totalDuration = totalDuration; }
    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
}
