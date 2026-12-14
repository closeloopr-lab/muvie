package com.shortreel.dto;

/** DTOs for /quint/media/*, /quint/order/*, and /quint/qiniu/* placeholder endpoints. This project's own design throughout. */
class MediaOrderDtos {
}

class DownloadInfoDto {
    public String episodeId;
    public String downloadUrl; // reuses the same signed-URL scheme as playback
    public Long expiresAtEpochMs;
}

class QiniuTokenDto {
    public String uploadToken;
    public Long expiresAtEpochMs;
}
