package com.shortreel.dto;
import java.util.List;

public class DynamicPostDto {
    public Long id;
    public Long appUserId;
    public String category;
    public Integer groupId;
    public String content;
    public List<String> imageUrls;
    public long likeCount;
    public Long createTime;
}
