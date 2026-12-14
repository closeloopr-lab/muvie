package com.shortreel.dto;

import java.util.List;

/**
 * DTOs for the /quint/user/* email-auth/interest/popup/misc endpoints and
 * /user/behavior/app/star/* social features. Field names copied from the
 * real client's decompiled POJOs (ThirdLoginBeans, HistoryLoginAccountBean,
 * UserLoginAwardInfo, PhoneNumCheckEmailResponse, AppPopupInfoConfig,
 * AppLocationPopupResponse, GenerateTokenBean, ContentPreferenceBean,
 * StarRankingVoteCountVO, StarMarqueeVO, StarRankingVO, UserRecordsVO,
 * UserVoteStatusVO, VoteRewardVO). Several real classes have nested bean
 * types (VoteRecordBean, VIPInfoBean, VoteRewardConfigVO, etc.) that are
 * flattened or simplified here rather than exhaustively mirrored — noted
 * per class. Business logic behind these is this project's own design.
 */
class UserProfileDtos {
}

class ThirdLoginBeanDto {
    public String avatar;
    public String loginType;
    public String nickName;
    public Integer userId;
    public Boolean vipAccount;
}

class HistoryLoginAccountDto {
    public String account;
    public String countryCode;
    public String headImgUrl;
    public Integer loginType;
    public Integer userId;
    public Integer vipLevel;
}

class UserLoginAwardInfoDto {
    public Boolean needPopup;
    public Integer rewardNum;
    public Integer rewardType;
}

class PhoneNumCheckEmailDto {
    public String email;
    public Boolean hasEmail;
}

class AppPopupInfoConfigDto {
    public Long popupId;
    public String popupUrl;
    public long validStartTime;
    public long validEndTime;
}

class AppLocationPopupResponseDto {
    public String popupType;
    public Boolean showPopup;
}

class GenerateTokenDto {
    public String advertisingToken;
    public String refreshToken;
    public String refreshResponseKey;
    public Long identityExpires;
    public Long refreshExpires;
    public Long refreshFrom;
}

class ContentPreferenceDto {
    public Integer menuId;
    public String menuName;
    public Integer sort;
    public List<String> labels; // real field is List<ContentPreferenceItem>; flattened to label names here
}

/** StarRankingVoteCountVO, real fields unchanged. */
class StarRankingVoteCountDto {
    public Integer availableVoteNum;
    public Integer availableAllVoteNum;
}

/** StarMarqueeVO, real fields unchanged. */
class StarMarqueeDto {
    public Long starId;
    public String starName;
    public String starImg;
    public Long userId;
    public String userNickname;
}

/** StarRankingVO, real fields unchanged. */
class StarRankingDto {
    public Long starId;
    public String starName;
    public String starImg;
    public Long groupId;
    public Long ranking;
    public Long votePoints;
    public boolean isFollowed;
    public Integer availableVoteNum;
    public Integer availableAllVoteNum;
}

/** UserVoteStatusVO; voteRewardConfigList simplified to an empty-by-default list of this project's own placeholder shape. */
class UserVoteStatusDto {
    public Integer availableVoteNum;
    public Integer votePoints;
    public Long userVoteTimes;
    public boolean isReward;
    public Long rewardConfigId;
    public List<Object> voteRewardConfigList = List.of();
}

/** VoteRewardVO, simplified the same way as UserVoteStatusDto. */
class VoteRewardDto {
    public Long currentTime;
    public Long userVoteTimes;
    public List<Object> voteRewardConfigList = List.of();
}

/** UserRecordsVO; VoteRecordBean flattened to (userId, votePoints). */
class UserRecordsDto {
    public VoteRecordDto currentUser;
    public List<VoteRecordDto> rankingList;
}

class VoteRecordDto {
    public Long userId;
    public Long votePoints;
}
