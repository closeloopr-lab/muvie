package com.shortreel.security;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Map;
import java.util.TreeMap;

/**
 * Builds the canonical string that gets signed for a request.
 *
 * Algorithmic shape (this is the part worth preserving from the research,
 * since it's a general technique rather than anyone's proprietary secret):
 *   - GET: sort query parameter keys, concatenate the VALUES only (not keys).
 *   - POST: recursively flatten the JSON body into every primitive value,
 *     visiting object keys in sorted order at every nesting level, and
 *     concatenate those values.
 *   - Append the request timestamp.
 *
 * The point of sorting is so the client and server independently arrive at
 * the exact same string without having to transmit it — only its signature.
 */
public final class CanonicalRequestBuilder {

    private CanonicalRequestBuilder() {
    }

    public static String fromQueryParams(Map<String, String> queryParams, long timestampMillis) {
        TreeMap<String, String> sorted = new TreeMap<>(queryParams);
        StringBuilder sb = new StringBuilder();
        for (String value : sorted.values()) {
            sb.append(value);
        }
        sb.append(timestampMillis);
        return sb.toString();
    }

    public static String fromJsonBody(JsonElement body, long timestampMillis) {
        StringBuilder sb = new StringBuilder();
        flatten(body, sb);
        sb.append(timestampMillis);
        return sb.toString();
    }

    private static void flatten(JsonElement element, StringBuilder sb) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            TreeMap<String, JsonElement> sorted = new TreeMap<>();
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                sorted.put(e.getKey(), e.getValue());
            }
            for (JsonElement child : sorted.values()) {
                flatten(child, sb);
            }
        } else if (element.isJsonArray()) {
            JsonArray arr = element.getAsJsonArray();
            for (JsonElement child : arr) {
                flatten(child, sb);
            }
        } else if (element.isJsonPrimitive()) {
            sb.append(element.getAsString());
        }
    }
}
