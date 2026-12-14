package com.shortreel.controller;

import com.shortreel.dto.UserInfoDto;
import com.shortreel.model.AppUser;
import com.shortreel.repository.AppUserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.NoSuchElementException;

/**
 * Path and HTTP method both confirmed from the researched client:
 * GET /quint/auth/userInfo (the "GET" is read directly off the client's
 * own Retrofit interface annotation, not guessed from the path).
 */
@RestController
public class UserController {

    private final AppUserRepository appUserRepository;

    public UserController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @GetMapping("/quint/auth/userInfo")
    public UserInfoDto userInfo(@RequestParam Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("unknown userId"));

        UserInfoDto dto = new UserInfoDto();
        dto.userId = user.getId() == null ? null : user.getId().intValue();
        dto.nickName = user.getNickName();
        dto.headImgUrl = user.getHeadImgUrl();
        dto.newUser = user.isNewUser();
        dto.loginType = "mobile"; // placeholder — this project's own login flow isn't built out yet

        dto.userAccountInfo = new UserInfoDto.UserAccountInfoDto();
        dto.userAccountInfo.coinCount = (long) user.getCoinBalance();

        dto.userVipInfo = new UserInfoDto.UserVipInfoDto();
        dto.userVipInfo.vipLevel = user.getVipLevel();
        dto.userVipInfo.status = user.isVip() ? 1 : 0;
        dto.userVipInfo.expireTime = user.getVipExpireTimeEpochMs();

        dto.userRelation = new UserInfoDto.UserRelationDto();
        dto.userRelation.fans = user.getFans();
        dto.userRelation.follows = user.getFollows();

        return dto;
    }
}
