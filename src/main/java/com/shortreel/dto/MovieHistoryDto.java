package com.shortreel.dto;

/**
 * Subset of the real client's module_base/beans/MovieHistory.java fields —
 * only the ones this project's WatchHistoryEntry actually stores. The real
 * POJO additionally carries display-only fields (cornerTag, tagList,
 * rankInfo, logContext, up-uploader info, country/year) that we never
 * captured a server source for; left out rather than invented.
 */
public class MovieHistoryDto {
    public String contentId;
    public Long contentEpisodeId;
    public Integer episodeNo;
    public Integer category;
    public String subType;
    public String dramaType;
    public String seriesName;
    public int progress;
    public Integer playTime;
    public Integer totalDuration;
    public Long timestamp;
}
