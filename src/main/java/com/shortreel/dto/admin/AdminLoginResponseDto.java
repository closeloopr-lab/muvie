package com.shortreel.dto.admin;

public class AdminLoginResponseDto {
    public String token;
    public long expiresInSeconds;

    public AdminLoginResponseDto(String token, long expiresInSeconds) {
        this.token = token;
        this.expiresInSeconds = expiresInSeconds;
    }
}
