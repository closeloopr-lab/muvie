package com.shortreel.dto.admin;

/** Body for POST /admin/episodes/{id}/video when registering an externally-hosted video instead of uploading a file. */
public class VideoRegisterRequestDto {
    public String sourceUrl;
}
