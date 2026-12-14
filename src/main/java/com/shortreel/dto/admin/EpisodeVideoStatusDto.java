package com.shortreel.dto.admin;

/** Response for GET /admin/episodes/{id}/status — what the admin SPA polls to drive its Uploading -> Processing -> Ready indicator. */
public class EpisodeVideoStatusDto {
    /** NOT_UPLOADED | UPLOADING | PROCESSING | READY | ERROR */
    public String state;
    public String errorMessage;
    public String playbackUrl; // populated once state == READY

    public EpisodeVideoStatusDto(String state, String errorMessage, String playbackUrl) {
        this.state = state;
        this.errorMessage = errorMessage;
        this.playbackUrl = playbackUrl;
    }
}
