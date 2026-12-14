package com.shortreel.controller;

import com.shortreel.model.AppUser;
import com.shortreel.repository.AppUserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Paths confirmed from the researched client:
 *   /usertask/app/short-drama/coin/sign-in
 *   /usertask/app/short-drama/coin/tasks
 *   /usertask/app/short-drama/coin/tasks/ad/reward/verify
 *
 * The researched client also has /coin/cards/exchange and
 * /coin/tasks/first-notification/reward which aren't implemented here yet —
 * genuinely out of scope for this pass, not something we have contract
 * details for. Reward amounts below are placeholders (see README);
 * nothing here reflects a real captured value.
 */
@RestController
@RequestMapping("/usertask/app/short-drama/coin")
public class CoinTaskController {

    private static final int SIGN_IN_REWARD_PLACEHOLDER = 10;

    private final AppUserRepository appUserRepository;

    public CoinTaskController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @PostMapping("/sign-in")
    public Map<String, Object> signIn(@RequestParam Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("unknown userId"));
        user.setCoinBalance(user.getCoinBalance() + SIGN_IN_REWARD_PLACEHOLDER);
        appUserRepository.save(user);
        return Map.of("rewardedCoins", SIGN_IN_REWARD_PLACEHOLDER, "newBalance", user.getCoinBalance());
    }

    @GetMapping("/tasks")
    public List<Map<String, Object>> tasks() {
        // Placeholder task list; the real client's task catalog (watch N
        // episodes, share, rate, etc.) was never captured server-side.
        return List.of(Map.of("taskId", "daily_sign_in", "rewardCoins", SIGN_IN_REWARD_PLACEHOLDER, "completed", false));
    }

    @PostMapping("/tasks/ad/reward/verify")
    public Map<String, Object> verifyAdReward(@RequestParam Long userId, @RequestParam String adTransactionId) {
        // Real implementation must verify adTransactionId against the ad
        // network's own server-to-server postback before crediting
        // anything — never trust this call alone. Stubbed as a no-op here.
        return Map.of("verified", false, "reason", "server-to-server ad verification not implemented");
    }
}
