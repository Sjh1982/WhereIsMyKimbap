package com.kimbap.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class StaticResourceHandler implements HttpHandler {
    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "application/javascript; charset=utf-8",
            "csv", "text/csv; charset=utf-8"
    );

    private final String staticVersion;

    public StaticResourceHandler() {
        this("dev");
    }

    public StaticResourceHandler(String staticVersion) {
        this.staticVersion = staticVersion;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String resourcePath = resolveResourcePath(exchange.getRequestURI().getPath());
        if (resourcePath == null) {
            sendNotFound(exchange);
            return;
        }

        try (InputStream inputStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                sendNotFound(exchange);
                return;
            }

            byte[] bytes = inputStream.readAllBytes();
            if ("index.html".equals(resourcePath)) {
                String html = new String(bytes, StandardCharsets.UTF_8)
                        .replace("__STATIC_VERSION__", staticVersion);
                bytes = html.getBytes(StandardCharsets.UTF_8);
            }
            exchange.getResponseHeaders().set("Content-Type", contentType(resourcePath));
            exchange.sendResponseHeaders(200, "HEAD".equalsIgnoreCase(method) ? -1 : bytes.length);
            if (!"HEAD".equalsIgnoreCase(method)) {
                try (OutputStream outputStream = exchange.getResponseBody()) {
                    outputStream.write(bytes);
                }
            }
        }
    }

    private String resolveResourcePath(String requestPath) {
        String normalized = requestPath == null || requestPath.equals("/") ? "/index.html" : requestPath;
        if (normalized.contains("..") || normalized.contains("\\")) {
            return null;
        }
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        return normalized;
    }

    private String contentType(String resourcePath) {
        int dotIndex = resourcePath.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == resourcePath.length() - 1) {
            return "application/octet-stream";
        }
        return CONTENT_TYPES.getOrDefault(resourcePath.substring(dotIndex + 1), "application/octet-stream");
    }

    private void sendNotFound(HttpExchange exchange) throws IOException {
        byte[] bytes = "Not Found".getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(404, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }
}
