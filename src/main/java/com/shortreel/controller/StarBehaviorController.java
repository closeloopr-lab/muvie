package com.shortreel.controller;

import com.shortreel.dto.*;
import com.shortreel.service.StarBehaviorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * All paths and HTTP methods confirmed from the researched client's own
 * Retrofit interface. Covers /user/behavior/app/star/*,
 * /user/behavior/app/favorites/tvLive/*, /user/behavior/app/feedback/*,
 * and /user/behavior/app/adCampaign/report.
 */
@RestController
public class StarBehaviorController {

    private final StarBehaviorService service;

    public StarBehaviorController(StarBehaviorService service) {
        this.service = service;
    }

    @GetMapping("/user/behavior/app/star/availableVote")
    public StarRankingVoteCountDto availableVote(@RequestParam Long userId) {
        return service.availableVote(userId);
    }

    @GetMapping("/user/behavior/app/star/history/ranking")
    public List<StarRankingDto> historyRanking() {
        return service.historyRanking();
    }

    @GetMapping("/user/behavior/app/star/marquee")
    public StarMarqueeDto marquee() {
        return service.marquee();
    }

    @GetMapping("/user/behavior/app/star/ranking")
    public List<StarRankingDto> ranking() {
        return service.ranking();
    }

    @GetMapping("/user/behavior/app/star/ranking/list")
    public List<StarRankingDto> rankingList() {
        return service.rankingList();
    }

    @PostMapping("/user/behavior/app/star/signin")
    public BaseEntryDto signin(@RequestParam Long userId, @RequestBody(required = false) Map<String, String> body) {
        return service.signin(userId, body == null ? null : body.get("starId"));
    }

    @GetMapping("/user/behavior/app/star/signin/num")
    public Integer signinNum(@RequestParam Long userId) {
        return service.signinNum(userId);
    }

    @GetMapping("/user/behavior/app/star/userVoteRecords")
    public UserRecordsDto userVoteRecords(@RequestParam Long userId) {
        return service.voteRecords(userId);
    }

    @PostMapping("/user/behavior/app/star/vote")
    public UserVoteStatusDto vote(@RequestParam Long userId, @RequestBody Map<String, Object> body) {
        String starId = String.valueOf(body.get("starId"));
        int points = body.get("votePoints") == null ? 1 : ((Number) body.get("votePoints")).intValue();
        return service.vote(userId, starId, points);
    }

    @GetMapping("/user/behavior/app/star/vote/record")
    public UserRecordsDto voteRecord(@RequestParam Long userId) {
        return service.voteRecords(userId);
    }

    @GetMapping("/user/behavior/app/star/vote/reward")
    public VoteRewardDto voteReward(@RequestParam Long userId) {
        return service.voteReward(userId);
    }

    @GetMapping("/user/behavior/app/star/voteRecordByStarId")
    public List<VoteRecordDto> voteRecordByStarId(@RequestParam Long userId, @RequestParam String starId) {
        return service.voteRecordByStarId(userId, starId);
    }

    @PostMapping("/user/behavior/app/favorites/tvLive/add")
    public BaseEntryDto addTvLiveFavorite(@RequestParam Long userId, @RequestBody Map<String, String> body) {
        return service.addTvLiveFavorite(userId, body.get("channelId"));
    }

    @PostMapping("/user/behavior/app/favorites/tvLive/delete")
    public BaseEntryDto removeTvLiveFavorite(@RequestParam Long userId, @RequestBody Map<String, String> body) {
        return service.removeTvLiveFavorite(userId, body.get("channelId"));
    }

    @GetMapping("/user/behavior/app/favorites/tvLive/page")
    public List<String> tvLiveFavoritesPage(@RequestParam Long userId) {
        return service.tvLiveFavoritesPage(userId);
    }

    @PostMapping("/user/behavior/app/feedback/recommendation")
    public BaseEntryDto feedbackRecommendation(@RequestBody(required = false) Map<String, Object> body) {
        return service.feedbackRecommendation();
    }

    @PostMapping("/user/behavior/app/feedback/v2/tvLive/add")
    public BaseEntryDto feedbackTvLive(@RequestBody(required = false) Map<String, Object> body) {
        return service.feedbackTvLive();
    }

    @PostMapping("/user/behavior/app/adCampaign/report")
    public BaseEntryDto reportAdCampaign(@RequestBody(required = false) Map<String, Object> body) {
        return service.reportAdCampaign();
    }
}
