package com.shortreel.surface;

import com.google.gson.Gson;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads src/main/resources/api-surface.json (generated from a direct grep of
 * the researched client's own decompiled code — see README "Confirmed real
 * endpoints" and the OpenAPI doc for how it was built) and exposes it as a
 * path -> entry lookup, so the full confirmed surface is routable even for
 * paths this project hasn't hand-implemented yet.
 */
@Component
public class ApiSurfaceRegistry {

    private final Map<String, ApiSurfaceEntry> byPath = new HashMap<>();

    public ApiSurfaceRegistry() {
        try (InputStreamReader reader = new InputStreamReader(
                new ClassPathResource("api-surface.json").getInputStream(), StandardCharsets.UTF_8)) {
            Gson gson = new Gson();
            RegistryFile file = gson.fromJson(reader, RegistryFile.class);
            for (ApiSurfaceEntry e : file.endpoints) {
                byPath.put(e.path, e);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load api-surface.json", e);
        }
    }

    public ApiSurfaceEntry lookup(String path) {
        return byPath.get(path);
    }

    public int size() {
        return byPath.size();
    }

    private static final class RegistryFile {
        List<ApiSurfaceEntry> endpoints;
    }
}
