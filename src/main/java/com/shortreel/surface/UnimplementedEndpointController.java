package com.shortreel.surface;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Routes every confirmed-but-not-yet-hand-implemented path from
 * api-surface.json so the full client surface is reachable (returns a
 * clear, honest 501 rather than a bare 404) instead of silently dropping
 * ~97% of the real app's endpoints.
 *
 * Spring routes any more specific @GetMapping/@PostMapping (AlbumController,
 * PlayInfoController, etc.) BEFORE this catch-all, so already-implemented
 * endpoints are unaffected.
 */
@RestController
public class UnimplementedEndpointController {

    private final ApiSurfaceRegistry registry;

    public UnimplementedEndpointController(ApiSurfaceRegistry registry) {
        this.registry = registry;
    }

    // Scoped to exactly the top-level path segments that appear in the
    // confirmed registry (see api-surface.json) — NOT a bare "/**". This
    // matters: Spring's RequestMappingHandlerMapping takes priority over
    // static-resource serving, so a true "/**" catch-all here would shadow
    // /openapi.json and break it. Scoping to real module prefixes avoids
    // that entirely rather than special-casing exclusions.
    @RequestMapping({
            "/account/**", "/activity/**", "/aggregation/**", "/cms/**", "/commodity/**",
            "/config/**", "/dynamic/**", "/in/**", "/live/**", "/media/**", "/message/**",
            "/order/**", "/quint/**", "/user/**", "/usertask/**"
    })
    public ResponseEntity<Map<String, Object>> handleUnimplemented(HttpServletRequest request) {
        String path = request.getRequestURI();
        ApiSurfaceEntry entry = registry.lookup(path);

        if (entry == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "No matching path in the confirmed client API surface or this project's own routes."
            ));
        }

        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(Map.of(
                "error", "not_implemented",
                "path", entry.path,
                "module", entry.module,
                "inferredMethod", entry.method,
                "methodConfidence", entry.method_confidence,
                "message", "Path confirmed as real in the researched client's own code; this project has not " +
                        "implemented real business logic behind it yet. See the OpenAPI doc at /openapi.json."
        ));
    }
}
