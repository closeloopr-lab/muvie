package com.shortreel.model;

import jakarta.persistence.*;

/**
 * A series/album in the catalog. Field names (contentId, cover, intro,
 * subType, category) track the real wire contract (see AlbumItemDto); the
 * entity itself and all stored content are original to this project.
 */
@Entity
@Table(name = "album")
public class Album {

    @Id
    private String contentId;

    private String title;
    private String cover;
    private String intro;
    private Integer category;
    private String subType;

    public String getContentId() { return contentId; }
    public void setContentId(String contentId) { this.contentId = contentId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCover() { return cover; }
    public void setCover(String cover) { this.cover = cover; }
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
    public Integer getCategory() { return category; }
    public void setCategory(Integer category) { this.category = category; }
    public String getSubType() { return subType; }
    public void setSubType(String subType) { this.subType = subType; }
}
