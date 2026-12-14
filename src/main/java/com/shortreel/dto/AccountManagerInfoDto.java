package com.shortreel.dto;
import java.util.List;

public class AccountManagerInfoDto {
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
