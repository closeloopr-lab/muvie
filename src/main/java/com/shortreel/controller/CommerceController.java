package com.shortreel.controller;

import com.shortreel.dto.*;
import com.shortreel.model.AppUser;
import com.shortreel.repository.AppUserRepository;
import com.shortreel.service.PaidVideoUnlockService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Covers the remaining commerce/coin-economy endpoints: /quint/commodity/*,
 * /commodity/app/market/vip/goods/shortRight, /account/app/point-coin-migration/*,
 * /account/app/vc/record/pageByUserId, /user/app/vipcode/submitVipCodeV2, and
 * /usertask/app/short-drama/coin/cards/*. Paths and HTTP methods confirmed
 * from the researched client's own Retrofit interface. userViewable/V2
 * reuses the real unlock-status logic already built for paidVideo/unlock;
 * everything else here (goods catalog, coin-card exchange rates, point/coin
 * migration, VIP-code redemption) is an honest placeholder — no real
 * pricing or catalog data was ever observed server-side.
 */
@RestController
public class CommerceController {

    private final PaidVideoUnlockService unlockService;
    private final AppUserRepository appUserRepository;

    public CommerceController(PaidVideoUnlockService unlockService, AppUserRepository appUserRepository) {
        this.unlockService = unlockService;
        this.appUserRepository = appUserRepository;
    }

    @PostMapping("/quint/commodity/paidVideoGoods/userViewable/V2")
    public CheckVideoPermissionResponseDto userViewable(@RequestParam Long userId, @RequestBody CheckVideoPermissionRequestDto request) {
        CheckVideoPermissionResponseDto dto = new CheckVideoPermissionResponseDto();
        var status = unlockService.checkStatus(userId, request.contentId);
        dto.viewable = status.name().equals("NO_NEED") || status.name().equals("UNLOCK");
        dto.paidMode = status.name().equals("NO_NEED") ? 0 : 1;
        return dto;
    }

    @PostMapping("/quint/commodity/user/rights/query")
    public UserRightsConfigDto userRights(@RequestParam Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("unknown userId"));
        UserRightsConfigDto dto = new UserRightsConfigDto();
        dto.vipLevelId = user.getVipLevel();
        dto.tvCastRightsClosed = !user.isVip();
        dto.tvHDRightsClosed = !user.isVip();
        return dto;
    }

    @GetMapping("/quint/commodity/vip/privilege/tv/rightsInterests")
    public List<String> vipTvRightsInterests(@RequestParam Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("unknown userId"));
        return user.isVip() ? List.of("tv") : List.of();
    }

    @GetMapping("/quint/commodity/banner/get")
    public List<Object> commodityBanner(@RequestParam(required = false) String funcPosition) {
        return List.of(); // placeholder — no promo-banner catalog built
    }

    @GetMapping("/quint/commodity/goods/list")
    public List<GoodsDto> goodsList(@RequestParam(required = false) String payChannel) {
        return List.of(); // placeholder — no real goods/pricing catalog
    }

    @GetMapping("/quint/commodity/goods/passport")
    public GoodsDto goodsPassport() {
        return new GoodsDto(); // placeholder
    }

    @GetMapping("/quint/commodity/goods/passportByCode")
    public GoodsDto goodsPassportByCode(@RequestParam(required = false) String goodsCode) {
        GoodsDto dto = new GoodsDto();
        dto.goodsCode = goodsCode;
        return dto;
    }

    @GetMapping("/quint/commodity/market/vip/goods/v3/list")
    public List<GoodsDto> vipGoodsListV3() {
        return List.of();
    }

    @GetMapping("/commodity/app/market/vip/goods/shortRight")
    public List<GoodsDto> vipGoodsShortRight() {
        return List.of();
    }

    @PostMapping("/quint/commodity/preferentialLog/ack")
    public BaseEntryDto preferentialLogAck(@RequestBody(required = false) Map<String, Object> body) {
        return BaseEntryDto.ok();
    }

    @PostMapping("/user/app/vipcode/submitVipCodeV2")
    public BaseEntryDto submitVipCode(@RequestParam Long userId, @RequestBody Map<String, String> body) {
        // Placeholder: real VIP-code catalog/redemption rules never captured — acknowledges without granting VIP.
        return BaseEntryDto.ok();
    }

    @GetMapping("/account/app/point-coin-migration/preview")
    public Map<String, Object> pointCoinMigrationPreview(@RequestParam Long userId) {
        return Map.of("migratableCoins", 0);
    }

    @PostMapping("/account/app/point-coin-migration/confirm")
    public BaseEntryDto pointCoinMigrationConfirm(@RequestParam Long userId) {
        return BaseEntryDto.ok();
    }

    @PostMapping("/account/app/vc/record/pageByUserId")
    public List<Object> vcRecordPage(@RequestParam(required = false) Long userId) {
        return List.of(); // placeholder — no "virtual currency" ledger-view feature built beyond coinBalance itself
    }

    @PostMapping("/usertask/app/short-drama/coin/cards/exchange")
    public CoinCardExchangeResponseDto coinCardExchange(@RequestParam Long userId, @RequestBody CoinCardExchangeRequestDto request) {
        CoinCardExchangeResponseDto dto = new CoinCardExchangeResponseDto();
        dto.status = "PLACEHOLDER_NOT_IMPLEMENTED";
        dto.cardStatus = "inactive";
        return dto;
    }

    @GetMapping("/usertask/app/short-drama/coin/cards/exchange/quote")
    public CoinCardExchangeResponseDto coinCardExchangeQuote() {
        CoinCardExchangeResponseDto dto = new CoinCardExchangeResponseDto();
        dto.coinCount = 0L;
        return dto;
    }

    @PostMapping("/usertask/app/short-drama/coin/tasks/first-notification/reward")
    public BaseEntryDto firstNotificationReward(@RequestParam(required = false) Long userId) {
        return BaseEntryDto.ok();
    }

    @PostMapping("/usertask/app/short-drama/coin/tasks/{taskCode}/complete")
    public BaseEntryDto completeTask(@PathVariable String taskCode, @RequestParam(required = false) Long userId) {
        return BaseEntryDto.ok();
    }

    @GetMapping("/usertask/app/short-drama/coin/tasks/{taskCode}/completed")
    public Boolean taskCompleted(@PathVariable String taskCode, @RequestParam(required = false) Long userId) {
        return false;
    }
}
