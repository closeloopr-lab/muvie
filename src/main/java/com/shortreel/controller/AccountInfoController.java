package com.shortreel.controller;

import com.shortreel.dto.*;
import com.shortreel.model.AppUser;
import com.shortreel.repository.AppUserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * All paths and HTTP methods confirmed from the researched client's own
 * Retrofit interface. Covers /user/simpleInfo/byId, /user/simpleInfoAndVipInfo,
 * /user/vip/*, /user/vipPromo/label.
 */
@RestController
public class AccountInfoController {

    private final AppUserRepository appUserRepository;

    public AccountInfoController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @GetMapping("/user/simpleInfo/byId")
    public AccountManagerInfoDto simpleInfoById(@RequestParam Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("unknown userId"));
        AccountManagerInfoDto dto = new AccountManagerInfoDto();
        dto.userId = user.getId().intValue();
        dto.nickName = user.getNickName();
        dto.portrait = user.getHeadImgUrl();
        return dto;
    }

    @PostMapping("/user/simpleInfoAndVipInfo")
    public AccountManagerInfoDto simpleInfoAndVipInfo(@RequestParam Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("unknown userId"));
        AccountManagerInfoDto dto = new AccountManagerInfoDto();
        dto.userId = user.getId().intValue();
        dto.nickName = user.getNickName();
        dto.portrait = user.getHeadImgUrl();
        return dto;
    }

    @GetMapping("/user/vip/all")
    public List<Object> vipAll() {
        return List.of(); // placeholder — no catalog of VIP tiers defined yet
    }

    @GetMapping("/user/vip/allWithExpire")
    public List<Object> vipAllWithExpire() {
        return List.of();
    }

    @GetMapping("/user/vip/myVipInfo")
    public MyVIPInfoDto myVipInfo(@RequestParam Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("unknown userId"));
        MyVIPInfoDto dto = new MyVIPInfoDto();
        dto.userId = user.getId();
        dto.discount = null;
        return dto;
    }

    @GetMapping("/user/vipPromo/label")
    public DetailVipPromoLabelDto vipPromoLabel() {
        DetailVipPromoLabelDto dto = new DetailVipPromoLabelDto();
        dto.showPromo = false;
        return dto;
    }
}
