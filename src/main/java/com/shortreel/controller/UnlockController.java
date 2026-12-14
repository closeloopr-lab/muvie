package com.shortreel.controller;

import com.shortreel.model.AppUser;
import com.shortreel.service.UnlockService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/unlock")
public class UnlockController {

    private final UnlockService unlockService;

    public UnlockController(UnlockService unlockService) {
        this.unlockService = unlockService;
    }

    public record UnlockRequest(Long userId, Long episodeId) {}
    public record UnlockResponse(int remainingCoins) {}

    @PostMapping("/coins")
    public UnlockResponse unlockWithCoins(@RequestBody UnlockRequest req) {
        AppUser user = unlockService.unlockWithCoins(req.userId(), req.episodeId());
        return new UnlockResponse(user.getCoinBalance());
    }

    @PostMapping("/ad-reward")
    public void unlockWithAd(@RequestBody UnlockRequest req) {
        // In production: called only from the ad network's server-to-server reward
        // callback (verified signature), never directly from the client app.
        unlockService.unlockWithAd(req.userId(), req.episodeId());
    }
}
