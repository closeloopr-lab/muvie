package com.shortreel.service;

import com.shortreel.dto.UnlockPaidVideoRequestDto;
import com.shortreel.dto.UnlockResult;
import com.shortreel.model.AppUser;
import com.shortreel.model.Episode;
import com.shortreel.model.EpisodeUnlock;
import com.shortreel.repository.AppUserRepository;
import com.shortreel.repository.EpisodeRepository;
import com.shortreel.repository.EpisodeUnlockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Implements the server side of POST /quint/order/paidVideo/unlock (path
 * confirmed from the researched client; this project's own implementation
 * of what happens when that endpoint is called).
 */
@Service
public class PaidVideoUnlockService {

    private final EpisodeRepository episodeRepository;
    private final EpisodeUnlockRepository unlockRepository;
    private final AppUserRepository appUserRepository;

    public PaidVideoUnlockService(EpisodeRepository episodeRepository,
                                   EpisodeUnlockRepository unlockRepository,
                                   AppUserRepository appUserRepository) {
        this.episodeRepository = episodeRepository;
        this.unlockRepository = unlockRepository;
        this.appUserRepository = appUserRepository;
    }

    /** Whether a given user already has access to a given episode, without attempting to pay. */
    public UnlockResult checkStatus(Long appUserId, String episodeId) {
        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new NoSuchElementException("unknown episodeId"));
        if (!episode.isPaid()) {
            return UnlockResult.NO_NEED;
        }
        Optional<EpisodeUnlock> existing = unlockRepository.findByAppUser_IdAndEpisodeId(appUserId, episodeId);
        return existing.isPresent() ? UnlockResult.UNLOCK : UnlockResult.LOCK;
    }

    /**
     * Attempts to unlock an episode per the request's buyMode/paidType/paidWay.
     * Idempotent: calling again after a successful unlock returns UNLOCK
     * without charging twice.
     */
    @Transactional
    public UnlockResult unlock(Long appUserId, UnlockPaidVideoRequestDto request) {
        Episode episode = episodeRepository.findById(request.getEpisodeId())
                .orElseThrow(() -> new NoSuchElementException("unknown episodeId"));

        if (!episode.isPaid()) {
            return UnlockResult.NO_NEED;
        }

        Optional<EpisodeUnlock> existing = unlockRepository.findByAppUser_IdAndEpisodeId(appUserId, request.getEpisodeId());
        if (existing.isPresent()) {
            return UnlockResult.UNLOCK;
        }

        AppUser user = appUserRepository.findById(appUserId)
                .orElseThrow(() -> new NoSuchElementException("unknown appUserId"));

        if (request.getPaidType() == UnlockPaidVideoRequestDto.PAID_TYPE_VIP_INFERRED && user.isVip()) {
            recordUnlock(user, request);
            return UnlockResult.UNLOCK;
        }

        if (request.getPaidType() == UnlockPaidVideoRequestDto.PAID_TYPE_COINS_INFERRED) {
            long cost = episode.getPrice();
            if (user.getCoinBalance() < cost) {
                return UnlockResult.LOCK; // insufficient balance; caller should surface a top-up prompt
            }
            user.setCoinBalance((int) (user.getCoinBalance() - cost));
            appUserRepository.save(user);
            recordUnlock(user, request);
            return UnlockResult.UNLOCK;
        }

        if (request.getPaidType() == UnlockPaidVideoRequestDto.PAID_TYPE_AD_REWARD_INFERRED) {
            // Real implementation should only credit this after verifying a
            // server-to-server reward postback from the ad network, never
            // from this client call alone. Left as a stub pending that
            // integration — see README.
            return UnlockResult.LOCK;
        }

        return UnlockResult.LOCK;
    }

    private void recordUnlock(AppUser user, UnlockPaidVideoRequestDto request) {
        EpisodeUnlock unlock = new EpisodeUnlock();
        unlock.setAppUser(user);
        unlock.setEpisodeId(request.getEpisodeId());
        unlock.setPaidType(request.getPaidType());
        unlockRepository.save(unlock);
    }
}
