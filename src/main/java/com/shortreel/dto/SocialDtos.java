package com.shortreel.dto;

import java.util.List;

/**
 * DTOs for the /quint/dynamic/*, /dynamic/*, and related social-feature
 * endpoints. CommentItemDto field names simplified from the real client's
 * module_comment/model/CommentItemBean.java (real POJO also carries
 * fansLevel/hasTranslate/ifShowAll/nested DynamicContentBean list — left
 * out here as this project has no fan-level or rich-content-comment system).
 */
class SocialDtos {
}

class CommentItemDto {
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

class DynamicPostDto {
    public Long id;
    public Long appUserId;
    public String category;
    public Integer groupId;
    public String content;
    public List<String> imageUrls;
    public long likeCount;
    public Long createTime;
}

class FollowStatusDto {
    public boolean following;
}
