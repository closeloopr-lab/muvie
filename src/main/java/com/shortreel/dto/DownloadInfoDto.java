package com.shortreel.dto;

public class DownloadInfoDto {
    public String episodeId;
    public String downloadUrl; // reuses the same signed-URL scheme as playback
    public Long expiresAtEpochMs;
}
