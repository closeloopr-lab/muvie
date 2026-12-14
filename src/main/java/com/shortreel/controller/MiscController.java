package com.shortreel.controller;

import com.shortreel.dto.BaseEntryDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * The final long tail of the confirmed 330-endpoint surface: ad/config
 * endpoints, in-app purchase/help misc (/in/*), subtitling, messaging,
 * gifting, "intimacy", screenshot save, update checks, and daily tasks.
 * Paths and HTTP methods confirmed from the researched client's own
 * Retrofit interface, except the four /in/* paths, which never matched a
 * literal string in that interface and keep their original naming-
 * convention guess (lowercase method in the registry) — flagged per
 * method. Every one of these is an honest placeholder: no ad-campaign
 * engine, feature-flag/config service, subtitle-translation provider,
 * messaging/notification system, gifting economy, "intimacy"/relationship
 * system, or app-update-channel exists in this project to back them with
 * real behavior, and that was true the moment research moved past the
 * client's request/response shapes — none of these were ever observed
 * server-side beyond path+verb.
 */
@RestController
public class MiscController {

    @GetMapping("/config/app/ad/campaignInfo")
    public Map<String, Object> adCampaignInfo() { return Map.of(); }

    @GetMapping("/config/app/business/switches")
    public Map<String, Boolean> businessSwitches() { return Map.of(); }

    @GetMapping("/config/app/pageRateLimit/get")
    public Map<String, Object> pageRateLimit() { return Map.of(); }

    @GetMapping("/quint/config/ad/abTest")
    public Map<String, Object> adAbTest() { return Map.of(); }

    @GetMapping("/quint/config/ad/config/v2")
    public Map<String, Object> adConfigV2() { return Map.of(); }

    @GetMapping("/quint/config/ad/path/config")
    public Map<String, Object> adPathConfig() { return Map.of(); }

    @GetMapping("/quint/config/domain/subtitles")
    public Map<String, Object> subtitleDomainConfig() { return Map.of(); }

    @GetMapping("/quint/config/home/popup")
    public Map<String, Object> configHomePopup() { return Map.of(); }

    @GetMapping("/quint/config/tip")
    public Map<String, Object> configTip() { return Map.of(); }

    @GetMapping("/quint/config/together/banner/{bannerType}")
    public Map<String, Object> togetherBanner(@PathVariable String bannerType) { return Map.of(); }

    @GetMapping("/quint/ab/configs/query")
    public Map<String, Object> abConfigsQuery() { return Map.of(); }

    @PostMapping("/quint/create/assessment")
    public BaseEntryDto createAssessment(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @GetMapping("/quint/gift/bannerConfigInfo")
    public Map<String, Object> giftBannerConfig() { return Map.of(); }

    @PostMapping("/quint/info/byId")
    public Map<String, Object> infoById(@RequestBody(required = false) Map<String, Object> body) { return Map.of(); }

    @PostMapping("/quint/info/edit")
    public BaseEntryDto infoEdit(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @GetMapping("/quint/intimacy/byId")
    public Map<String, Object> intimacyById(@RequestParam(required = false) Long userId) { return Map.of(); }

    @GetMapping("/quint/message/community/read")
    public BaseEntryDto messageCommunityRead() { return BaseEntryDto.ok(); }

    @PostMapping("/quint/message/station/getGroupsByType")
    public List<Object> messageStationGroupsByType(@RequestBody(required = false) Map<String, Object> body) { return List.of(); }

    @PostMapping("/quint/message/station/page")
    public List<Object> messageStationPage(@RequestBody(required = false) Map<String, Object> body) { return List.of(); }

    @DeleteMapping("/quint/message/station/del/{groupId}")
    public BaseEntryDto messageStationDelete(@PathVariable String groupId) { return BaseEntryDto.ok(); }

    @PostMapping("/quint/message/subscribe")
    public BaseEntryDto messageSubscribe(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @GetMapping("/message/app/recall/incentive")
    public Map<String, Object> messageRecallIncentive() { return Map.of(); }

    @GetMapping("/quint/reserve/more")
    public List<Object> reserveMore() { return List.of(); }

    @PostMapping("/quint/screenshot/img/save")
    public BaseEntryDto screenshotSave(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @GetMapping("/quint/update/calendar")
    public List<Object> updateCalendar() { return List.of(); }

    @GetMapping("/quint/update/list")
    public List<Object> updateList() { return List.of(); }

    @PostMapping("/quint/usertask/doTask/daily")
    public BaseEntryDto doTaskDaily(@RequestParam(required = false) Long userId) { return BaseEntryDto.ok(); }

    @GetMapping("/quint/usertask/passport/shortPlay/queryJumpConfig")
    public Map<String, Object> passportJumpConfig() { return Map.of(); }

    @GetMapping("/usertask/app/striking/task")
    public List<Object> strikingTask() { return List.of(); }

    @PostMapping("/media/subtitling/getSubtitlingContent")
    public Map<String, Object> subtitlingContent(@RequestBody(required = false) Map<String, Object> body) { return Map.of(); }

    @PostMapping("/order/app/pay/vip/subscription/cancel")
    public BaseEntryDto orderVipSubscriptionCancel(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @PostMapping("/cms/app/channel/recommend/getPop")
    public Map<String, Object> channelRecommendPop(@RequestBody(required = false) Map<String, Object> body) { return Map.of(); }

    @PostMapping("/cms/app/movieDrama/playEndRecommendPlaylist")
    public List<Object> movieDramaPlayEndRecommend(@RequestBody(required = false) Map<String, Object> body) { return List.of(); }

    // --- the 4 /in/* paths: never matched a literal string in the real
    // Retrofit interface, so method is still the original naming-convention
    // guess (lowercase in the registry), not a confirmed verb. ---

    @GetMapping("/in/art/STAR")
    public Map<String, Object> inArtStar() { return Map.of(); }

    @PostMapping("/in/buy")
    public BaseEntryDto inBuy(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }

    @GetMapping("/in/help2")
    public Map<String, Object> inHelp2() { return Map.of(); }

    @PostMapping("/in/proxyPay/buy")
    public BaseEntryDto inProxyPayBuy(@RequestBody(required = false) Map<String, Object> body) { return BaseEntryDto.ok(); }
}
