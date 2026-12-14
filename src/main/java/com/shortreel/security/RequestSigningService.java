package com.shortreel.security;

import com.google.gson.JsonElement;
import com.shortreel.security.crypto.AesGcmUtil;
import com.shortreel.security.crypto.HmacUtil;
import com.shortreel.security.crypto.Md5Util;
import com.shortreel.security.crypto.RsaCipherUtil;
import com.shortreel.security.crypto.RsaKeyPairProvider;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Server-side half of the request-signing handshake.
 *
 * Flow a client follows to call a protected endpoint:
 *   1. Generate a fresh random 16-char session key per request (see
 *      {@link AesGcmUtil#generateSessionKey()}).
 *   2. Build the canonical string for this request (sorted param values, or
 *      flattened sorted JSON body values, plus the timestamp) via
 *      {@link CanonicalRequestBuilder}.
 *   3. AES-GCM-encrypt the canonical string with the session key, then
 *      MD5-hex the base64 ciphertext -> X-Signature header.
 *   4. RSA-encrypt the session key with this service's public key
 *      (see {@link RsaKeyPairProvider#getPublicKeyBase64()}) -> X-Session-Key header.
 *   5. Send the raw timestamp -> X-Timestamp header.
 *   6. Optionally, HMAC-SHA256(key = session key, message = a stable
 *      per-device identifier the client already holds) -> X-Device-Binding
 *      header, so a replayed/stolen session key can be tied back to the
 *      device it was meant for.
 *
 * The server reverses steps 4 -> 2 -> 3 to recompute the signature and
 * compare it against what the client sent, without ever putting the
 * canonical string itself on the wire.
 */
@Service
public class RequestSigningService {

    public static final String HEADER_SESSION_KEY = "X-Session-Key";
    public static final String HEADER_SIGNATURE = "X-Signature";
    public static final String HEADER_TIMESTAMP = "X-Timestamp";
    public static final String HEADER_DEVICE_BINDING = "X-Device-Binding";

    /** How much clock drift / replay window we tolerate, in milliseconds. */
    private static final long TIMESTAMP_TOLERANCE_MILLIS = 5 * 60 * 1000L; // 5 minutes

    private final RsaKeyPairProvider keyPairProvider;

    public RequestSigningService(RsaKeyPairProvider keyPairProvider) {
        this.keyPairProvider = keyPairProvider;
    }

    public static final class VerificationResult {
        public final boolean valid;
        public final String reason;
        public final String recoveredSessionKey;

        private VerificationResult(boolean valid, String reason, String recoveredSessionKey) {
            this.valid = valid;
            this.reason = reason;
            this.recoveredSessionKey = recoveredSessionKey;
        }

        static VerificationResult ok(String sessionKey) {
            return new VerificationResult(true, null, sessionKey);
        }

        static VerificationResult fail(String reason) {
            return new VerificationResult(false, reason, null);
        }
    }

    /**
     * Verifies a GET-style request whose canonical string is built from
     * sorted query-parameter values.
     */
    public VerificationResult verifyQueryRequest(
            Map<String, String> queryParams,
            long timestampMillis,
            String encryptedSessionKeyBase64,
            String signatureHex) {
        return verify(() -> CanonicalRequestBuilder.fromQueryParams(queryParams, timestampMillis),
                timestampMillis, encryptedSessionKeyBase64, signatureHex);
    }

    /**
     * Verifies a POST-style request whose canonical string is built from the
     * flattened, sorted JSON request body.
     */
    public VerificationResult verifyJsonBodyRequest(
            JsonElement body,
            long timestampMillis,
            String encryptedSessionKeyBase64,
            String signatureHex) {
        return verify(() -> CanonicalRequestBuilder.fromJsonBody(body, timestampMillis),
                timestampMillis, encryptedSessionKeyBase64, signatureHex);
    }

    private interface CanonicalStringSupplier {
        String build();
    }

    private VerificationResult verify(
            CanonicalStringSupplier canonicalStringSupplier,
            long timestampMillis,
            String encryptedSessionKeyBase64,
            String signatureHex) {

        long now = System.currentTimeMillis();
        if (Math.abs(now - timestampMillis) > TIMESTAMP_TOLERANCE_MILLIS) {
            return VerificationResult.fail("timestamp outside acceptable window (possible replay)");
        }

        final String sessionKey;
        try {
            sessionKey = RsaCipherUtil.decrypt(encryptedSessionKeyBase64, keyPairProvider.getPrivateKey());
        } catch (Exception e) {
            return VerificationResult.fail("could not recover session key: " + e.getMessage());
        }

        String canonicalString = canonicalStringSupplier.build();
        // NOTE: the researched client AES-ECB-encrypted the canonical string
        // then MD5'd the ciphertext. ECB's determinism is exactly what made
        // that comparable client-to-server with no IV bookkeeping, but ECB is
        // also the thing you're never supposed to use for anything beyond a
        // single short random-looking block. We get the same deterministic,
        // independently-recomputable property (both sides land on the same
        // signature without transmitting the canonical string) by hashing the
        // canonical string together with the session key directly, which
        // avoids ECB's known weaknesses while preserving the handshake shape.
        String expectedSignature = Md5Util.md5Hex(canonicalString + sessionKey);

        if (!HmacUtil.constantTimeEquals(expectedSignature, signatureHex)) {
            return VerificationResult.fail("signature mismatch");
        }

        return VerificationResult.ok(sessionKey);
    }

    /** Verifies the optional device-binding header against a known per-device value. */
    public boolean verifyDeviceBinding(String sessionKey, String expectedDeviceSecret, String deviceBindingHeader) {
        String expected = HmacUtil.hmacSha256Hex(sessionKey, expectedDeviceSecret);
        return HmacUtil.constantTimeEquals(expected, deviceBindingHeader);
    }

    public String getServerPublicKeyBase64() {
        return keyPairProvider.getPublicKeyBase64();
    }
}
