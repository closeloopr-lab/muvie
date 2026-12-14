package com.shortreel.dto;
import java.util.List;

public class CheckVideoPermissionRequestDto {
    public Integer category;
    public String contentId;
    public long episodeId; // real field is actually an episode numeric id, separate from episodeId-as-string used elsewhere in this project — kept as-is to match the real request shape
}
