package com.shortreel.dto;

import com.google.gson.annotations.SerializedName;

/**
 * Catalog list-item shape.
 *
 * Field names below are not invented — they match the exact
 * @SerializedName values found on the researched client's own
 * RecommendAlbumItemVO (confirmed by direct source inspection), which tells
 * us precisely what shape the real client expects back from its catalog
 * endpoints. No other detail (actual catalog content, images, etc.) is
 * implied or copied — this is just the wire shape.
 */
public class AlbumItemDto {

    @SerializedName("contentId")
    private String contentId;

    @SerializedName("title")
    private String title;

    @SerializedName("cover")
    private String cover;

    @SerializedName("intro")
    private String intro;

    @SerializedName("category")
    private Integer category;

    @SerializedName("subType")
    private String subType;

    public AlbumItemDto() {
    }

    public AlbumItemDto(String contentId, String title, String cover, String intro, Integer category, String subType) {
        this.contentId = contentId;
        this.title = title;
        this.cover = cover;
        this.intro = intro;
        this.category = category;
        this.subType = subType;
    }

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
