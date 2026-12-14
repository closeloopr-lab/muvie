package com.shortreel.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * Thin client for the Cloudflare Stream REST API — the admin/upload tool's
 * chosen managed-transcoding backend (see README "Cloudflare Stream vs Mux"
 * for why). No in-house ffmpeg/encoding pipeline: every upload is handed
 * off here and Cloudflare does the actual transcoding + storage + CDN
 * delivery. All of this is this project's own integration code; nothing
 * here was observed in the researched client (which uses a completely
 * different, iJiami-locked backend).
 *
 * Two ways an admin can attach video to an episode (POST /admin/episodes/{id}/video):
 *  - a direct file upload, proxied server-side to Cloudflare's "direct
 *    creator upload" endpoint. Fine for an internal admin tool's scale;
 *    a true direct-browser-to-Cloudflare upload (skipping this backend
 *    entirely for very large files) is a reasonable future improvement,
 *    not built for v1.
 *  - a sourceUrl, registered via Cloudflare's "copy from URL" endpoint,
 *    for video that's already hosted somewhere reachable.
 *
 * Cloudflare account/credentials are read from config and may be blank in
 * local dev (see application.yml) — every method here will throw a
 * RestClientException in that case rather than silently pretending to
 * succeed; callers (AdminEpisodeController) are expected to catch that and
 * surface a clear error rather than crash the whole request.
 */
@Service
public class CloudflareStreamService {

    private final RestTemplate restTemplate = new RestTemplate();

    private final String apiBaseUrl;
    private final String accountId;
    private final String apiToken;

    public CloudflareStreamService(
            @Value("${shortreel.video.cloudflare.api-base-url}") String apiBaseUrl,
            @Value("${shortreel.video.cloudflare.account-id}") String accountId,
            @Value("${shortreel.video.cloudflare.api-token}") String apiToken) {
        this.apiBaseUrl = apiBaseUrl;
        this.accountId = accountId;
        this.apiToken = apiToken;
    }

    public record UploadResult(String cloudflareUid) {}

    public enum ProcessingState { UPLOADING, PROCESSING, READY, ERROR, UNKNOWN }

    public record VideoStatus(ProcessingState state, String errorMessage) {}

    /** Proxies a browser-uploaded file to Cloudflare's direct-creator-upload endpoint. */
    @SuppressWarnings("unchecked")
    public UploadResult uploadVideo(MultipartFile file) {
        requireConfigured();

        // Step 1: ask Cloudflare for a one-time direct-upload URL + uid.
        Map<String, Object> directUploadBody = Map.of("maxDurationSeconds", 21600);
        HttpHeaders jsonHeaders = authHeaders();
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map> directUploadResp = restTemplate.postForEntity(
                apiBaseUrl + "/accounts/" + accountId + "/stream/direct_upload",
                new HttpEntity<>(directUploadBody, jsonHeaders),
                Map.class);

        Map<String, Object> directUploadResult = (Map<String, Object>) directUploadResp.getBody().get("result");
        String uploadUrl = (String) directUploadResult.get("uploadURL");
        String uid = (String) directUploadResult.get("uid");

        // Step 2: stream the actual file bytes to that one-time URL.
        MultiValueMap<String, Object> uploadBody = new LinkedMultiValueMap<>();
        uploadBody.add("file", toResource(file));
        HttpHeaders uploadHeaders = new HttpHeaders();
        uploadHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        restTemplate.postForEntity(uploadUrl, new HttpEntity<>(uploadBody, uploadHeaders), String.class);

        return new UploadResult(uid);
    }

    /** Registers an already-hosted video (admin supplies a URL instead of a file). */
    @SuppressWarnings("unchecked")
    public UploadResult registerFromUrl(String sourceUrl) {
        requireConfigured();

        HttpHeaders headers = authHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                apiBaseUrl + "/accounts/" + accountId + "/stream/copy",
                new HttpEntity<>(Map.of("url", sourceUrl), headers),
                Map.class);

        Map<String, Object> result = (Map<String, Object>) resp.getBody().get("result");
        return new UploadResult((String) result.get("uid"));
    }

    /** Polls Cloudflare for an asset's current transcoding state. */
    @SuppressWarnings("unchecked")
    public VideoStatus getStatus(String cloudflareUid) {
        requireConfigured();

        HttpHeaders headers = authHeaders();
        ResponseEntity<Map> resp = restTemplate.exchange(
                apiBaseUrl + "/accounts/" + accountId + "/stream/" + cloudflareUid,
                HttpMethod.GET, new HttpEntity<>(headers), Map.class);

        Map<String, Object> result = (Map<String, Object>) resp.getBody().get("result");
        boolean readyToStream = Boolean.TRUE.equals(result.get("readyToStream"));
        Map<String, Object> status = (Map<String, Object>) result.get("status");
        String state = status == null ? null : (String) status.get("state");
        String errorMessage = status == null ? null : (String) status.get("errorReasonText");

        if (readyToStream) {
            return new VideoStatus(ProcessingState.READY, null);
        }
        if ("error".equals(state)) {
            return new VideoStatus(ProcessingState.ERROR, errorMessage);
        }
        if ("queued".equals(state) || "inprogress".equals(state) || "downloading".equals(state)) {
            return new VideoStatus(ProcessingState.PROCESSING, null);
        }
        if ("pendingupload".equals(state)) {
            return new VideoStatus(ProcessingState.UPLOADING, null);
        }
        return new VideoStatus(ProcessingState.UNKNOWN, null);
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(apiToken);
        return headers;
    }

    private void requireConfigured() {
        if (accountId == null || accountId.isBlank() || apiToken == null || apiToken.isBlank()) {
            throw new RestClientException(
                    "Cloudflare Stream is not configured: set SHORTREEL_CLOUDFLARE_ACCOUNT_ID and "
                            + "SHORTREEL_CLOUDFLARE_API_TOKEN before using /admin/episodes/{id}/video.");
        }
    }

    private static ByteArrayResource toResource(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            return new ByteArrayResource(bytes) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };
        } catch (IOException e) {
            throw new RestClientException("failed to read uploaded file", e);
        }
    }
}
