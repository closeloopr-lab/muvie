package com.shortreel.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Response shape for the playback-info endpoint.
 *
 * Field names match the researched client's MoviePlayInfo bean exactly
 * (confirmed by direct source inspection of the decompiled client) — this is
 * the wire contract the real client parses, not an invented shape. mediaUrl
 * is where this project's own signed, short-lived playback URL goes (see
 * VideoTokenService) — there is no real CDN wired up behind it.
 */
public class MoviePlayInfoDto {

    @SerializedName("mediaUrl")
    private String mediaUrl;

    @SerializedName("currentDefinition")
    private String currentDefinition;

    @SerializedName("currentAdvanced")
    private Boolean currentAdvanced;

    @SerializedName("definitionList")
    private List<VideoDefinitionDto> definitionList;

    @SerializedName("totalDuration")
    private Long totalDuration;

    @SerializedName("movieEpisodeOpeningTime")
    private Integer movieEpisodeOpeningTime;

    @SerializedName("movieEpisodeEndingTime")
    private Integer movieEpisodeEndingTime;

    @SerializedName("shareUnlockWatchRemainingTime")
    private Integer shareUnlockWatchRemainingTime;

    @SerializedName("businessType")
    private Integer businessType;

    @SerializedName("allowEnterDetail")
    private Integer allowEnterDetail;

    @SerializedName("episodeId")
    private String episodeId;

    @SerializedName("coverHorizontalUrl")
    private String coverHorizontalUrl;

    @SerializedName("upName")
    private String upName;

    @SerializedName("name")
    private String name;

    public MoviePlayInfoDto() {
    }

    // Getters and setters.
    public String getMediaUrl() { return mediaUrl; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
    public String getCurrentDefinition() { return currentDefinition; }
    public void setCurrentDefinition(String currentDefinition) { this.currentDefinition = currentDefinition; }
    public Boolean getCurrentAdvanced() { return currentAdvanced; }
    public void setCurrentAdvanced(Boolean currentAdvanced) { this.currentAdvanced = currentAdvanced; }
    public List<VideoDefinitionDto> getDefinitionList() { return definitionList; }
    public void setDefinitionList(List<VideoDefinitionDto> definitionList) { this.definitionList = definitionList; }
    public Long getTotalDuration() { return totalDuration; }
    public void setTotalDuration(Long totalDuration) { this.totalDuration = totalDuration; }
    public Integer getMovieEpisodeOpeningTime() { return movieEpisodeOpeningTime; }
    public void setMovieEpisodeOpeningTime(Integer movieEpisodeOpeningTime) { this.movieEpisodeOpeningTime = movieEpisodeOpeningTime; }
    public Integer getMovieEpisodeEndingTime() { return movieEpisodeEndingTime; }
    public void setMovieEpisodeEndingTime(Integer movieEpisodeEndingTime) { this.movieEpisodeEndingTime = movieEpisodeEndingTime; }
    public Integer getShareUnlockWatchRemainingTime() { return shareUnlockWatchRemainingTime; }
    public void setShareUnlockWatchRemainingTime(Integer shareUnlockWatchRemainingTime) { this.shareUnlockWatchRemainingTime = shareUnlockWatchRemainingTime; }
    public Integer getBusinessType() { return businessType; }
    public void setBusinessType(Integer businessType) { this.businessType = businessType; }
    public Integer getAllowEnterDetail() { return allowEnterDetail; }
    public void setAllowEnterDetail(Integer allowEnterDetail) { this.allowEnterDetail = allowEnterDetail; }
    public String getEpisodeId() { return episodeId; }
    public void setEpisodeId(String episodeId) { this.episodeId = episodeId; }
    public String getCoverHorizontalUrl() { return coverHorizontalUrl; }
    public void setCoverHorizontalUrl(String coverHorizontalUrl) { this.coverHorizontalUrl = coverHorizontalUrl; }
    public String getUpName() { return upName; }
    public void setUpName(String upName) { this.upName = upName; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
