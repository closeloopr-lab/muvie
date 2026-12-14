package com.shortreel.security;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Applies {@link RequestSigningService} to every request under the real,
 * dex-confirmed API namespaces (/quint/**, /usertask/**, /order/**,
 * /commodity/**, /account/**) except the handshake endpoint itself (which
 * hands out the server's RSA public key) and the H2 console used for local
 * dev.
 *
 * /admin/** is also explicitly excluded: none of SIGNED_PREFIXES matches
 * it, so this filter would already never apply there, but the admin/upload
 * tool's requirements call out specifically that this filter "must never
 * apply" to it — this makes that guarantee explicit and future-proof
 * (survives SIGNED_PREFIXES ever being broadened) rather than incidental.
 * Admin auth is entirely separate (AdminJwtAuthenticationFilter, on its
 * own SecurityFilterChain — see SecurityConfig).
 */
@Component
public class RequestSigningFilter extends OncePerRequestFilter {

    private static final String[] SIGNED_PREFIXES = {
            "/quint/", "/usertask/", "/order/", "/commodity/", "/account/"
    };

    private final RequestSigningService signingService;

    public RequestSigningFilter(RequestSigningService signingService) {
        this.signingService = signingService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.equals("/api/handshake/public-key") || path.startsWith("/h2-console") || path.startsWith("/admin/")) {
            return true;
        }
        for (String prefix : SIGNED_PREFIXES) {
            if (path.startsWith(prefix)) {
                return false; // signed
            }
        }
        return true; // not a recognized API namespace -> don't apply signing
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String sessionKeyHeader = request.getHeader(RequestSigningService.HEADER_SESSION_KEY);
        String signatureHeader = request.getHeader(RequestSigningService.HEADER_SIGNATURE);
        String timestampHeader = request.getHeader(RequestSigningService.HEADER_TIMESTAMP);

        if (sessionKeyHeader == null || signatureHeader == null || timestampHeader == null) {
            reject(response, "missing signing headers");
            return;
        }

        long timestamp;
        try {
            timestamp = Long.parseLong(timestampHeader);
        } catch (NumberFormatException e) {
            reject(response, "malformed timestamp");
            return;
        }

        RequestSigningService.VerificationResult result;

        if ("GET".equalsIgnoreCase(request.getMethod())) {
            Map<String, String> params = flattenParams(request);
            result = signingService.verifyQueryRequest(params, timestamp, sessionKeyHeader, signatureHeader);
            if (!result.valid) {
                reject(response, result.reason);
                return;
            }
            chain.doFilter(request, response);
            return;
        } else {
            ContentCachingRequestWrapper wrapped = new ContentCachingRequestWrapper(request);
            // Must read the body once to cache it, then re-wrap for downstream handlers.
            byte[] body = StreamUtils.copyToByteArray(wrapped.getInputStream());
            String bodyString = new String(body, StandardCharsets.UTF_8);
            JsonElement json = bodyString.isBlank() ? null : JsonParser.parseString(bodyString);

            result = signingService.verifyJsonBodyRequest(json, timestamp, sessionKeyHeader, signatureHeader);
            if (!result.valid) {
                reject(response, result.reason);
                return;
            }
            chain.doFilter(wrapped, response);
            return;
        }
    }

    private Map<String, String> flattenParams(HttpServletRequest request) {
        Map<String, String> out = new LinkedHashMap<>();
        Enumeration<String> names = request.getParameterNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            out.put(name, request.getParameter(name));
        }
        return out;
    }

    private void reject(HttpServletResponse response, String reason) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"signature_verification_failed\",\"reason\":\"" + reason + "\"}");
    }
}
