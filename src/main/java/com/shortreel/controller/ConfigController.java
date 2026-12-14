package com.shortreel.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Path confirmed from the researched client: /quint/config/version/info/get.
 *
 * Deliberately NOT implemented: the researched client's real server used
 * this kind of endpoint's "versionStatus" field (published/auditing/
 * stopped/removed) to detect when it was running under app-store review and
 * suppress aggressive monetization UI (VIP popups, unread badges) only for
 * reviewers — while showing the full aggressive UI to everyone else. That's
 * a Play Store policy violation (deceptive review behavior), not just a
 * weak practice, and it's excluded here on purpose. This endpoint returns
 * the same status to every caller, always.
 */
@RestController
public class ConfigController {

    @GetMapping("/quint/config/version/info/get")
    public Map<String, Object> versionInfo() {
        return Map.of(
                "versionStatus", "published",
                "latestVersionCode", 1,
                "forceUpdate", false
        );
    }
}
