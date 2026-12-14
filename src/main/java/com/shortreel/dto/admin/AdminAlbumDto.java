package com.shortreel.dto.admin;

import com.shortreel.model.Album;
import com.shortreel.model.ContentStatus;

import java.time.Instant;

/** Used both as the admin tool's request body (create/edit) and response shape for an Album. */
public class AdminAlbumDto {
    public String contentId;
    public String title;
    public String cover;
    public String intro;
    public Integer category;
    public String subType;
    public ContentStatus status;
    public Instant createdAt;

    public static AdminAlbumDto from(Album album) {
        AdminAlbumDto dto = new AdminAlbumDto();
        dto.contentId = album.getContentId();
        dto.title = album.getTitle();
        dto.cover = album.getCover();
        dto.intro = album.getIntro();
        dto.category = album.getCategory();
        dto.subType = album.getSubType();
        dto.status = album.getStatus();
        dto.createdAt = album.getCreatedAt();
        return dto;
    }
}
