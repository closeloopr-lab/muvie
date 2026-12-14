package com.shortreel.controller;

import com.shortreel.dto.*;
import com.shortreel.model.Episode;
import com.shortreel.repository.EpisodeRepository;
import com.shortreel.service.VideoTokenService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Covers /quint/media/{downloadInfo,batchDownloadInfo,retryDownloadInfo,
 * {infoPath}}, /quint/order/* (coin-agency orders, ad-unlock count, renewal
 * cancel, Google IAP verify, pay/user/check), and /quint/qiniu/app/*
 * (upload tokens). Paths and HTTP methods confirmed from the researched
 * client's own Retrofit interface. Download URLs reuse the real signed-URL
 * scheme already built for playback (VideoTokenService). Order/IAP/coin-
 * agency and Qiniu upload tokens are honest placeholders — this project
 * has no real payment-processor or object-storage integration wired up.
 */
@RestController
public class MediaOrderController {

    private final EpisodeRepository episodeRepository;
    private final VideoTokenService videoTokenService;

    public MediaOrderController(EpisodeRepository episodeRepository, VideoTokenService videoTokenService) {
        this.episodeRepository = episodeRepository;
        this.videoTokenService = videoTokenService;
    }

    @GetMapping("/quint/media/downloadInfo")
    public DownloadInfoDto downloadInfo(@RequestParam String episodeId) {
        return downloadInfoFor(episodeId);
    }

    @GetMapping("/quint/media/retryDownloadInfo")
    public DownloadInfoDto retryDownloadInfo(@RequestParam String episodeId) {
        return downloadInfoFor(episodeId);
    }

    @PostMapping("/quint/media/batchDownloadInfo")
    public List<DownloadInfoDto> batchDownloadInfo(@RequestBody List<String> episodeIds) {
        return episodeIds.stream().map(this::downloadInfoFor).toList();
    }

    @GetMapping("/quint/media/{infoPath}")
    public DownloadInfoDto mediaInfoByPath(@PathVariable String infoPath, @RequestParam(required = false) String episodeId) {
        // Dynamic @Path endpoint discovered via the Retrofit-interface scan
        // (see README); real literal segment values were never captured, so
        // this treats any value the same as downloadInfo.
        return episodeId == null ? new DownloadInfoDto() : downloadInfoFor(episodeId);
    }

    private DownloadInfoDto downloadInfoFor(String episodeId) {
        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new NoSuchElementException("unknown episodeId"));
        DownloadInfoDto dto = new DownloadInfoDto();
        dto.episodeId = episodeId;
        dto.downloadUrl = videoTokenService.generateSignedPlaybackUrl(episode.getMediaAssetKey());
        dto.expiresAtEpochMs = System.currentTimeMillis() + 3600_000L;
        return dto;
    }

    @PostMapping("/quint/order/coinAgency/createOrder")
    public Map<String, Object> coinAgencyCreateOrder(@RequestParam(required = false) Long userId, @RequestBody(required = false) Map<String, Object> body) {
        return Map.of("orderId", UUID.randomUUID().toString(), "status", "PLACEHOLDER_NOT_IMPLEMENTED");
    }

    @GetMapping("/quint/order/coinAgency/payOrders")
    public List<Object> coinAgencyPayOrders() { return List.of(); }

    @GetMapping("/quint/order/coinAgency/saleOrders")
    public List<Object> coinAgencySaleOrders() { return List.of(); }

    @GetMapping("/quint/order/paidVideo/adUnlockCount")
    public Integer adUnlockCount(@RequestParam(required = false) Long userId, @RequestParam(required = false) String episodeId) {
        return 0; // placeholder — no ad-reward-unlock counter table built
    }

    @PostMapping("/quint/order/paidVideo/renewal/cancel")
    public BaseEntryDto cancelRenewal(@RequestParam(required = false) Long userId) {
        return BaseEntryDto.ok();
    }

    @PostMapping("/quint/order/pay/google/inapp/verify")
    public BaseEntryDto verifyGoogleInapp(@RequestBody(required = false) Map<String, Object> body) {
        // Placeholder: real receipt verification needs the Google Play
        // Developer API and this project's own product IDs — never built.
        return BaseEntryDto.ok();
    }

    @GetMapping("/quint/order/pay/user/check")
    public Map<String, Object> payUserCheck(@RequestParam(required = false) Long userId) {
        return Map.of("canPay", true);
    }

    @GetMapping("/quint/qiniu/app/token")
    public QiniuTokenDto qiniuToken() {
        QiniuTokenDto dto = new QiniuTokenDto();
        dto.uploadToken = "PLACEHOLDER-NO-REAL-OBJECT-STORAGE-WIRED-UP";
        dto.expiresAtEpochMs = System.currentTimeMillis() + 3600_000L;
        return dto;
    }

    @GetMapping("/quint/qiniu/app/multipleFileToken")
    public List<QiniuTokenDto> qiniuMultipleFileToken(@RequestParam(defaultValue = "1") int count) {
        return java.util.stream.IntStream.range(0, count).mapToObj(i -> qiniuToken()).toList();
    }
}
