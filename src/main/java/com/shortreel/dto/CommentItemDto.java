package com.shortreel.dto;
import java.util.List;

public class CommentItemDto {
    public Long id;
    public String content;
    public Integer fromUserId;
    public String fromNickName;
    public String fromHeadImg;
    public Long createTime;
    public Integer likeNum;
    public Integer likeStatus;
    public Boolean deleted;
}
