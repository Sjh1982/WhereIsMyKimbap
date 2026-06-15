package com.kimbap.controller;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;

public class HttpRequestParams {
    private final Map<String, String> values;

    private HttpRequestParams(Map<String, String> values) {
        this.values = values;
    }

    public static HttpRequestParams fromQuery(String query) {
        return new HttpRequestParams(parse(query));
    }

    public static HttpRequestParams fromFormBody(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return new HttpRequestParams(parse(body));
    }

    public String get(String key) {
        return values.get(key);
    }

    public String getOrDefault(String key, String defaultValue) {
        return values.getOrDefault(key, defaultValue);
    }

    public Long getLong(String key) {
        String value = values.get(key);
        return value == null || value.isBlank() ? null : Long.parseLong(value);
    }

    public int getIntOrDefault(String key, int defaultValue) {
        String value = values.get(key);
        return value == null || value.isBlank() ? defaultValue : Integer.parseInt(value);
    }

    public double getDoubleOrDefault(String key, double defaultValue) {
        String value = values.get(key);
        return value == null || value.isBlank() ? defaultValue : Double.parseDouble(value);
    }

    private static Map<String, String> parse(String rawParams) {
        Map<String, String> parsed = new HashMap<>();
        if (rawParams == null || rawParams.isBlank()) {
            return parsed;
        }

        String[] params = rawParams.split("&");
        for (String param : params) {
            String[] pair = param.split("=", 2);
            if (pair.length < 2) continue;

            String key = pair[0].trim();
            String value = URLDecoder.decode(pair[1].trim(), StandardCharsets.UTF_8);
            parsed.put(key, value);
        }
        return parsed;
    }
}
