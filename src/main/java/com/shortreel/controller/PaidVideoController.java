package com.shortreel.controller;

import com.shortreel.dto.UnlockPaidVideoRequestDto;
import com.shortreel.dto.UnlockResult;
import com.shortreel.service.PaidVideoUnlockService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Path confirmed from the researched client: /quint/order/paidVideo/unlock. */
@RestController
public class PaidVideoController {

    private final PaidVideoUnlockService unlockService;

    public PaidVideoController(PaidVideoUnlockService unlockService) {
        this.unlockService = unlockService;
    }

    @PostMapping("/quint/order/paidVideo/unlock")
    public UnlockResult unlock(@RequestParam Long userId, @RequestBody UnlockPaidVideoRequestDto request) {
        return unlockService.unlock(userId, request);
    }
}
