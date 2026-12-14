package com.shortreel.dto.admin;

import com.shortreel.model.ContentStatus;
import com.shortreel.model.Episode;

import java.time.Instant;

/** Used both as the admin tool's request body (create/edit) and response shape for an Episode. */
public class AdminEpisodeDto {
    public String episodeId;
    public String albumContentId;
    public String name;
    public Integer sequenceNumber;
    public String coverHorizontalUrl;
    public boolean paid;
    public long price;
    public ContentStatus status;
    public String mediaAssetKey;
    public Instant createdAt;

    public static AdminEpisodeDto from(Episode episode) {
        AdminEpisodeDto dto = new AdminEpisodeDto();
        dto.episodeId = episode.getEpisodeId();
        dto.albumContentId = episode.getAlbum() == null ? null : episode.getAlbum().getContentId();
        dto.name = episode.getName();
        dto.sequenceNumber = episode.getSequenceNumber();
        dto.coverHorizontalUrl = episode.getCoverHorizontalUrl();
        dto.paid = episode.isPaid();
        dto.price = episode.getPrice();
        dto.status = episode.getStatus();
        dto.mediaAssetKey = episode.getMediaAssetKey();
        dto.createdAt = episode.getCreatedAt();
        return dto;
    }
}
