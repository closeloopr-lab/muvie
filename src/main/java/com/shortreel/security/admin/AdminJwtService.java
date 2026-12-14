package com.shortreel.security.admin;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Issues and verifies the admin tool's own JWTs — entirely separate from
 * the mobile client's device/session tokens (AuthService) and from the
 * RSA request-signing handshake (RequestSigningService). Uses jjwt, already
 * on the classpath for other purposes in this project.
 */
@Service
public class AdminJwtService {

    private static final String CLAIM_ADMIN_USER_ID = "aid";

    private final SecretKey key;
    private final long ttlSeconds;

    public AdminJwtService(
            @Value("${shortreel.admin.jwt-secret}") String secret,
            @Value("${shortreel.admin.jwt-ttl-seconds}") long ttlSeconds) {
        // HMAC-SHA key derived from the configured secret. jjwt requires at
        // least 256 bits for HS256; pad defensively so a short dev secret
        // doesn't throw at startup (production should set a real 32+ byte
        // secret via SHORTREEL_ADMIN_JWT_SECRET regardless).
        byte[] raw = secret.getBytes(StandardCharsets.UTF_8);
        if (raw.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(raw, 0, padded, 0, raw.length);
            raw = padded;
        }
        this.key = Keys.hmacShaKeyFor(raw);
        this.ttlSeconds = ttlSeconds;
    }

    public String issueToken(Long adminUserId, String username) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .claim(CLAIM_ADMIN_USER_ID, adminUserId)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(key)
                .compact();
    }

    public long getTtlSeconds() {
        return ttlSeconds;
    }

    /** @return the verified claims, or null if the token is missing/expired/invalid. */
    public Claims verify(String token) {
        try {
            return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public static Long adminUserId(Claims claims) {
        return claims.get(CLAIM_ADMIN_USER_ID, Long.class);
    }
}
