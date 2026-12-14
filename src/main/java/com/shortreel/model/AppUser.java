package com.shortreel.model;

import jakarta.persistence.*;

@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String deviceOrAccountId;

    // PLACEHOLDER: the researched client has a full coin economy (sign-in
    // bonuses, task rewards, per-episode prices) but we never captured the
    // server's actual starting balance or pricing — only that the wire
    // contract uses a `price` (long) field per UnlockPaidVideoRequestDto.
    // Pick real values when you decide your own economy.
    private int coinBalance = 0;

    private boolean vip = false;

    // Added for GET /quint/auth/userInfo. Field names mirror the real
    // UserInfo/UserAccountInfo/UserVipInfo POJOs read out of the client's
    // own decompiled module_base/beans/UserInfo.java; values below are
    // placeholders (this is a fresh backend, not the researched service),
    // never the real app's actual user data.
    private String nickName;
    private String headImgUrl;
    private Integer vipLevel;      // null = no VIP; matches UserVipInfo.vipLevel
    private Long vipExpireTimeEpochMs; // matches UserVipInfo.expireTime
    private Integer fans = 0;      // matches UserInfo.UserRelation.fans
    private Integer follows = 0;   // matches UserInfo.UserRelation.follows
    private boolean newUser = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDeviceOrAccountId() { return deviceOrAccountId; }
    public void setDeviceOrAccountId(String deviceOrAccountId) { this.deviceOrAccountId = deviceOrAccountId; }
    public int getCoinBalance() { return coinBalance; }
    public void setCoinBalance(int coinBalance) { this.coinBalance = coinBalance; }
    public boolean isVip() { return vip; }
    public void setVip(boolean vip) { this.vip = vip; }
    public String getNickName() { return nickName; }
    public void setNickName(String nickName) { this.nickName = nickName; }
    public String getHeadImgUrl() { return headImgUrl; }
    public void setHeadImgUrl(String headImgUrl) { this.headImgUrl = headImgUrl; }
    public Integer getVipLevel() { return vipLevel; }
    public void setVipLevel(Integer vipLevel) { this.vipLevel = vipLevel; }
    public Long getVipExpireTimeEpochMs() { return vipExpireTimeEpochMs; }
    public void setVipExpireTimeEpochMs(Long vipExpireTimeEpochMs) { this.vipExpireTimeEpochMs = vipExpireTimeEpochMs; }
    public Integer getFans() { return fans; }
    public void setFans(Integer fans) { this.fans = fans; }
    public Integer getFollows() { return follows; }
    public void setFollows(Integer follows) { this.follows = follows; }
    public boolean isNewUser() { return newUser; }
    public void setNewUser(boolean newUser) { this.newUser = newUser; }
}
