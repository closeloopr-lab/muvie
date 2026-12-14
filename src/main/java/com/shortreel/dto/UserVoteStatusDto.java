package com.shortreel.dto;
import java.util.List;

public class UserVoteStatusDto {
    public Integer availableVoteNum;
    public Integer votePoints;
    public Long userVoteTimes;
    public boolean isReward;
    public Long rewardConfigId;
    public List<Object> voteRewardConfigList = List.of();
}
