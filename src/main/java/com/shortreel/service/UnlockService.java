package com.shortreel.service;

import com.shortreel.model.*;
import com.shortreel.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UnlockService {

    private final AppUserRepository userRepo;
    private final EpisodeRepository episodeRepo;
    private final UnlockRecordRepository unlockRepo;
    private final int unlockCost;

    public UnlockService(AppUserRepository userRepo, EpisodeRepository episodeRepo,
                          UnlockRecordRepository unlockRepo,
                          @Value("${shortreel.coins.unlock-cost}") int unlockCost) {
        this.userRepo = userRepo;
        this.episodeRepo = episodeRepo;
        this.unlockRepo = unlockRepo;
        this.unlockCost = unlockCost;
    }

    public boolean isUnlocked(Long userId, Long episodeId, Episode episode) {
        boolean withinFreeWindow = episode.getEpisodeNumber() <= episode.getSeries().getFreeEpisodeCount();
        return withinFreeWindow || unlockRepo.existsByUserIdAndEpisodeId(userId, episodeId);
    }

    /** Spend coins to unlock one episode. Throws if balance is insufficient or already unlocked. */
    @Transactional
    public AppUser unlockWithCoins(Long userId, Long episodeId) {
        AppUser user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("user not found"));
        Episode episode = episodeRepo.findById(episodeId)
                .orElseThrow(() -> new IllegalArgumentException("episode not found"));

        if (unlockRepo.existsByUserIdAndEpisodeId(userId, episodeId)) {
            return user; // idempotent — already unlocked, don't double-charge
        }
        if (user.getCoinBalance() < unlockCost) {
            throw new IllegalStateException("insufficient coin balance");
        }

        user.setCoinBalance(user.getCoinBalance() - unlockCost);
        userRepo.save(user);

        UnlockRecord record = new UnlockRecord();
        record.setUser(user);
        record.setEpisode(episode);
        record.setMethod(UnlockRecord.UnlockMethod.COINS);
        unlockRepo.save(record);

        return user;
    }

    /**
     * Unlock via rewarded ad. The ad-watch completion itself must be verified server-side
     * via the ad network's server-to-server callback (e.g. AdMob/TradPlus/Pangle rewarded-ad
     * postback) before this is called — never trust a bare client "I watched it" flag.
     */
    @Transactional
    public void unlockWithAd(Long userId, Long episodeId) {
        AppUser user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("user not found"));
        Episode episode = episodeRepo.findById(episodeId)
                .orElseThrow(() -> new IllegalArgumentException("episode not found"));

        if (unlockRepo.existsByUserIdAndEpisodeId(userId, episodeId)) return;

        UnlockRecord record = new UnlockRecord();
        record.setUser(user);
        record.setEpisode(episode);
        record.setMethod(UnlockRecord.UnlockMethod.AD);
        unlockRepo.save(record);
    }
}
