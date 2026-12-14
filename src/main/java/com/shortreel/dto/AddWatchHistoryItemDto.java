package com.shortreel.dto;

/**
 * Mirrors the real client's module_base/beans/AddWatchHistoryItemData.java
 * field names exactly (no @SerializedName overrides in the original, so
 * these serialize as their own field names). POST /quint/behavior/app/
 * addWatchHistory sends a JSON array of these (confirmed from the client's
 * Retrofit interface: the method parameter is List&lt;AddWatchHistoryItemData&gt;,
 * i.e. the real app batches progress updates rather than sending one at a time.
 */
public class AddWatchHistoryItemDto {
    public Integer category;
    public String contentId;
    public String subType;
    public Long timestamp;
    public int progress;
    public Integer episodeNo;
    public Long contentEpisodeId;
    public Integer totalDuration;
    public Integer playTime;
    public String seriesName;
    public String dramaType;
}
