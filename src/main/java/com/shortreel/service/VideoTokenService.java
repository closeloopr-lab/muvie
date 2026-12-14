package com.shortreel.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.InvalidKeyException;
import java.time.Instant;
import java.util.HexFormat;

/**
 * Generates short-lived, HMAC-signed playback URLs.
 *
 * Deliberately modeled on Akamai's "EdgeAuth" token-auth scheme, because the
 * PCAP capture of the investigated app showed its video CDN is Akamai
 * (akm-cdn-play-v3.<domain>). Whatever CDN you actually put in front of this
 * (Cloudflare Stream, Mux, Akamai, CloudFront signed URLs) uses the same
 * underlying idea: client never gets a bare, permanent file URL — it gets a
 * URL (or token) that is only valid for a short window and only for the
 * resource it was issued for.
 *
 * Token format: st=<issuedAt>~exp=<expiry>~acl=<path>~hmac=<hex(HMAC-SHA256(data,key))>
 * where data = "st=<issuedAt>~exp=<expiry>~acl=<path>"
 *
 * This token is appended to the request as a query parameter. The edge/CDN
 * (or, until you have a real CDN, this same backend acting as an origin
 * check) verifies the hmac and the expiry before serving bytes.
 *
 * Added for the admin/upload tool: episodes uploaded through /admin now get
 * a real Cloudflare Stream asset instead of a bare mediaAssetKey (see
 * CloudflareStreamService). resolvePlaybackUrl() is the one entry point
 * every client-facing controller should call — it recognizes a Cloudflare
 * Stream asset (mediaAssetKey prefixed CLOUDFLARE_STREAM_PREFIX) and
 * returns Cloudflare's own playback manifest URL for it, falling back to
 * the placeholder Akamai-style HMAC signing above for anything else (e.g.
 * episodes seeded before a real CDN was wired up, or in tests).
 */
@Service
public class VideoTokenService {

    /** Prefix CloudflareStreamService stores on Episode.mediaAssetKey, e.g. "cf-stream:<uid>". */
    public static final String CLOUDFLARE_STREAM_PREFIX = "cf-stream:";

    private final byte[] signingKey;
    private final long ttlSeconds;
    private final String cdnBaseUrl;
    private final String cloudflarePlaybackBaseUrl;

    public VideoTokenService(
            @Value("${shortreel.video.signing-key}") String signingKey,
            @Value("${shortreel.video.token-ttl-seconds}") long ttlSeconds,
            @Value("${shortreel.video.cdn-base-url}") String cdnBaseUrl,
            @Value("${shortreel.video.cloudflare.playback-base-url}") String cloudflarePlaybackBaseUrl) {
        this.signingKey = signingKey.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = ttlSeconds;
        this.cdnBaseUrl = cdnBaseUrl;
        this.cloudflarePlaybackBaseUrl = cloudflarePlaybackBaseUrl;
    }

    /**
     * The one playback-URL entry point client-facing controllers should
     * use. Resolves a Cloudflare Stream asset to its real HLS manifest URL
     * if mediaAssetKey points at one; otherwise falls back to the
     * placeholder Akamai-style signed URL.
     *
     * @param mediaAssetKey the Episode's stored asset key (may be null if no video was ever uploaded)
     */
    public String resolvePlaybackUrl(String mediaAssetKey) {
        if (mediaAssetKey == null) {
            return null;
        }
        if (mediaAssetKey.startsWith(CLOUDFLARE_STREAM_PREFIX)) {
            String uid = mediaAssetKey.substring(CLOUDFLARE_STREAM_PREFIX.length());
            // videodelivery.net is Cloudflare Stream's account-agnostic
            // playback domain — works for any account's video UID without
            // needing that account's customer-code subdomain.
            return cloudflarePlaybackBaseUrl + "/" + uid + "/manifest/video.m3u8";
        }
        return generateSignedPlaybackUrl(mediaAssetKey);
    }

    /**
     * @param mediaAssetKey the storage key / path for this episode's HLS manifest
     * @return a fully-formed, time-limited playback URL
     */
    public String generateSignedPlaybackUrl(String mediaAssetKey) {
        long now = Instant.now().getEpochSecond();
        long exp = now + ttlSeconds;
        String acl = "/" + mediaAssetKey;

        String data = "st=" + now + "~exp=" + exp + "~acl=" + acl;
        String hmacHex = hmacSha256Hex(data, signingKey);
        String token = data + "~hmac=" + hmacHex;

        return cdnBaseUrl + acl + "?token=" + token;
    }

    /** Verify a token presented back by a client/edge — use this at the CDN/origin check. */
    public boolean isValid(String acl, String token) {
        try {
            String[] parts = token.split("~hmac=");
            if (parts.length != 2) return false;
            String data = parts[0];
            String providedHmac = parts[1];

            if (!data.contains("acl=" + acl)) return false;

            long exp = Long.parseLong(extractField(data, "exp"));
            if (Instant.now().getEpochSecond() > exp) return false;

            String expectedHmac = hmacSha256Hex(data, signingKey);
            return constantTimeEquals(expectedHmac, providedHmac);
        } catch (Exception e) {
            return false;
        }
    }

    private static String extractField(String data, String key) {
        for (String part : data.split("~")) {
            if (part.startsWith(key + "=")) {
                return part.substring(key.length() + 1);
            }
        }
        throw new IllegalArgumentException("missing field " + key);
    }

    private static String hmacSha256Hex(String data, byte[] key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("HMAC signing failed", e);
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
