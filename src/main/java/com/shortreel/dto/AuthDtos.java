package com.shortreel.dto;

import java.util.List;

/**
 * DTOs for the /quint/auth/*, /user/mobile/*, and /user/mobileBind/* endpoints.
 * Field names are copied from the real client's own decompiled POJOs
 * (LoginInfo.java, CountryCodeVo.java, DeviceManagerBean.java,
 * MobileQueryVO.java, CheckVipSubscribeBean.java, LoggedInLogoutRequest.java,
 * net/bean/BaseEntry.java) — not invented. Kept package-private and bundled
 * into one file since each is small; only the business logic behind them
 * (AuthService) is this project's own design.
 */
class AuthDtos {
}

class LoginInfoDto {
    public String token;
    public String activityPageUrl;
    public String event;
    public Integer inviteStatus;
    public String isShareUnlock;
    public String receiveMsg;
    public UserInfoDto userInfo;
}

class CountryCodeDto {
    public String areaCode;
    public String countryCode;
}

class DeviceManagerDto {
    public Integer deviceLimit;
    public Integer isMaster;
    public DeviceDto masterDevice;
    public List<DeviceDto> devices;
}

class DeviceDto {
    public String deviceId;
    public String deviceModel;
    public String system;
    public String loginPlatform;
    public String lastActiveTime;
    public Boolean currentDevice;
}

class MobileQueryDto {
    public String avatar;
    public boolean isExist;
    public boolean isPwd;
    public boolean isVerifyAccount;
    public String nickName;
    public long userId;
}

class CheckVipSubscribeDto {
    public boolean hasActiveSubscription;
    public boolean hasAppleSubscription;
    public boolean hasGoogleSubscription;
    public boolean hasH5Subscription;
    public boolean subscriptionExpireTime;
    public String subscriptionType;
    public String canCancel;
}

class LoggedInLogoutRequestDto {
    public String deviceId;
    public String loginPlatform;
}

class BaseEntryDto {
    public String code;
    public String message;
    public Object data;

    public static BaseEntryDto ok() {
        BaseEntryDto d = new BaseEntryDto();
        d.code = "0";
        d.message = "ok";
        return d;
    }
}
