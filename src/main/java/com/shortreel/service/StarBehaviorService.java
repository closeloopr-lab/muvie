package com.shortreel.service;

import com.shortreel.dto.*;
import com.shortreel.model.UserSocialAction;
import com.shortreel.model.UserSocialAction.ActionType;
import com.shortreel.repository.UserSocialActionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Backs /user/behavior/app/star/* (star-of-the-show voting/sign-in) and
 * /user/behavior/app/favorites/tvLive/* and /user/behavior/app/feedback/*.
 * Real response POJOs (StarRankingVO, UserVoteStatusVO, etc.) read from the
 * decompiled tree give real field names; there is no real star/content
 * catalog in this project, so ranking lists are placeholder-empty while the
 * vote/sign-in actions themselves are real, persisted writes.
 */
@Service
public class StarBehaviorService {

    private final UserSocialActionRepository actionRepository;

    public StarBehaviorService(UserSocialActionRepository actionRepository) {
        this.actionRepository = actionRepository;
    }

    public StarRankingVoteCountDto availableVote(Long userId) {
        StarRankingVoteCountDto dto = new StarRankingVoteCountDto();
        dto.availableVoteNum = 1; // placeholder daily allotment — real economy never captured
        dto.availableAllVoteNum = 1;
        return dto;
    }

    public List<StarRankingDto> historyRanking() { return List.of(); }
    public StarMarqueeDto marquee() { return new StarMarqueeDto(); }
    public List<StarRankingDto> ranking() { return List.of(); }
    public List<StarRankingDto> rankingList() { return List.of(); }

    public Integer signinNum(Long userId) {
        return (int) actionRepository.countByAppUserIdAndActionType(userId, ActionType.STAR_SIGNIN);
    }

    @Transactional
    public BaseEntryDto signin(Long userId, String starId) {
        recordAction(userId, ActionType.STAR_SIGNIN, starId, 1);
        return BaseEntryDto.ok();
    }

    public UserRecordsDto voteRecords(Long userId) {
        UserRecordsDto dto = new UserRecordsDto();
        dto.currentUser = new VoteRecordDto();
        dto.currentUser.userId = userId;
        List<UserSocialAction> votes = actionRepository.findByAppUserIdAndActionType(userId, ActionType.STAR_VOTE);
        dto.currentUser.votePoints = votes.stream().mapToLong(UserSocialAction::getMagnitude).sum();
        dto.rankingList = List.of();
        return dto;
    }

    @Transactional
    public UserVoteStatusDto vote(Long userId, String starId, int points) {
        recordAction(userId, ActionType.STAR_VOTE, starId, points);
        UserVoteStatusDto dto = new UserVoteStatusDto();
        dto.availableVoteNum = 0;
        dto.votePoints = points;
        dto.userVoteTimes = 1L;
        dto.isReward = false;
        return dto;
    }

    public VoteRewardDto voteReward(Long userId) {
        VoteRewardDto dto = new VoteRewardDto();
        dto.currentTime = System.currentTimeMillis();
        dto.userVoteTimes = actionRepository.countByAppUserIdAndActionType(userId, ActionType.STAR_VOTE);
        return dto;
    }

    public List<VoteRecordDto> voteRecordByStarId(Long userId, String starId) {
        return List.of();
    }

    @Transactional
    public BaseEntryDto addTvLiveFavorite(Long userId, String channelId) {
        recordAction(userId, ActionType.TV_LIVE_FAVORITE, channelId, 0);
        return BaseEntryDto.ok();
    }

    @Transactional
    public BaseEntryDto removeTvLiveFavorite(Long userId, String channelId) {
        actionRepository.deleteByAppUserIdAndActionTypeAndTargetId(userId, ActionType.TV_LIVE_FAVORITE, channelId);
        return BaseEntryDto.ok();
    }

    public List<String> tvLiveFavoritesPage(Long userId) {
        return actionRepository.findByAppUserIdAndActionType(userId, ActionType.TV_LIVE_FAVORITE)
                .stream().map(UserSocialAction::getTargetId).toList();
    }

    public BaseEntryDto feedbackRecommendation() { return BaseEntryDto.ok(); }
    public BaseEntryDto feedbackTvLive() { return BaseEntryDto.ok(); }
    public BaseEntryDto reportAdCampaign() { return BaseEntryDto.ok(); }

    private void recordAction(Long userId, ActionType type, String targetId, long magnitude) {
        UserSocialAction action = actionRepository.findByAppUserIdAndActionTypeAndTargetId(userId, type, targetId)
                .orElseGet(UserSocialAction::new);
        action.setAppUserId(userId);
        action.setActionType(type);
        action.setTargetId(targetId);
        action.setMagnitude(action.getMagnitude() == null ? magnitude : action.getMagnitude() + magnitude);
        actionRepository.save(action);
    }
}
