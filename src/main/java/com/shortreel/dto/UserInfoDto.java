package com.shortreel.dto;

/**
 * Response shape for GET /quint/auth/userInfo.
 *
 * Top-level field names, and the nested UserAccountInfo/UserVipInfo/
 * UserRelation shapes, are copied from the real client's own
 * module_base/beans/UserInfo.java (@SerializedName annotations read
 * directly out of the decompiled tree). The real POJO has additional
 * fields this project has no use for yet (coinAgencyIdentity,
 * guildCenterVo, userShieldInfo, bio/birthday/city/sex, etc.) — left out
 * here rather than filled with invented data; add them if a feature needs
 * them, copying the real field name at that point too.
 */
public class UserInfoDto {

    public Integer userId;
    public String nickName;
    public String headImgUrl;
    public String mobile;
    public String email;
    public String countryCode;
    public String loginType;      // matches UserInfo.UserLoginType enum: mobile/email/facebook/apple/google
    public Boolean newUser;
    public Boolean hasBindMobile;
    public Boolean needBindEmail;
    public Integer role;

    public UserAccountInfoDto userAccountInfo;
    public UserVipInfoDto userVipInfo;
    public UserRelationDto userRelation;

    public static class UserAccountInfoDto {
        public Long coinCount;
        public Boolean isFirstPay;
        public Boolean hasActiveExchangeCard;
    }

    public static class UserVipInfoDto {
        public Integer vipLevel;   // null when not VIP
        public Integer status;
        public Long expireTime;   // epoch millis
        public Boolean otherVip;
    }

    public static class UserRelationDto {
        public Integer fans;
        public Integer follows;
    }
}
