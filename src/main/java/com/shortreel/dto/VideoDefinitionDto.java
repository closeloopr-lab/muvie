package com.shortreel.dto;

import com.google.gson.annotations.SerializedName;

/**
 * One playable quality/definition option for an episode (e.g. "720p").
 * Field names match the researched client's VideoDefinition bean exactly.
 */
public class VideoDefinitionDto {

    @SerializedName("code")
    private String code; // e.g. "480p" / "720p" / "1080p"

    @SerializedName("description")
    private String description;

    @SerializedName("fullDescription")
    private String fullDescription;

    @SerializedName("advanced")
    private Boolean advanced; // true if this definition requires VIP/paid tier

    @SerializedName("vip")
    private Boolean vip;

    @SerializedName("login")
    private Boolean login; // true if this definition requires the user to be logged in

    @SerializedName("isCached")
    private Boolean isCached;

    public VideoDefinitionDto() {
    }

    public VideoDefinitionDto(String code, String description, String fullDescription,
                               Boolean advanced, Boolean vip, Boolean login, Boolean isCached) {
        this.code = code;
        this.description = description;
        this.fullDescription = fullDescription;
        this.advanced = advanced;
        this.vip = vip;
        this.login = login;
        this.isCached = isCached;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFullDescription() { return fullDescription; }
    public void setFullDescription(String fullDescription) { this.fullDescription = fullDescription; }
    public Boolean getAdvanced() { return advanced; }
    public void setAdvanced(Boolean advanced) { this.advanced = advanced; }
    public Boolean getVip() { return vip; }
    public void setVip(Boolean vip) { this.vip = vip; }
    public Boolean getLogin() { return login; }
    public void setLogin(Boolean login) { this.login = login; }
    public Boolean getCached() { return isCached; }
    public void setCached(Boolean cached) { isCached = cached; }
}
