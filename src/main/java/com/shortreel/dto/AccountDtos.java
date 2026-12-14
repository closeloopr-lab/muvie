package com.shortreel.dto;

import java.util.List;

/**
 * Field names copied from the real client's AccountManagerInfo, MyVIPInfoBean,
 * and DetailVipPromoLabel POJOs; nested AccountManagerSubscribeInfo/
 * AccountManagerVipInfo/VIPInfoBean lists are simplified to empty-by-default
 * placeholder lists rather than exhaustively mirrored.
 */
class AccountDtos {
}

class AccountManagerInfoDto {
    public Integer userId;
    public String nickName;
    public String portrait;
    public String mobile;
    public String email;
    public String countryCode;
    public String loginType;
    public String googleId;
    public List<Object> subscribeGoods = List.of();
    public List<Object> vipInfos = List.of();
}

class MyVIPInfoDto {
    public Long userId;
    public String discount;
    public String subscript;
    public List<Object> vipLevels = List.of();
}

class DetailVipPromoLabelDto {
    public String promoMessage;
    public Boolean showPromo;
}
