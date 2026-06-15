package com.kimbap.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static final String CONFIG_PATH = "app.properties";

    private final Properties properties;

    public AppConfig() {
        this.properties = loadProperties();
    }

    public int serverPort() {
        return Integer.parseInt(properties.getProperty("server.port", "8080").trim());
    }

    public String staticVersion() {
        return properties.getProperty("static.version", "dev").trim();
    }

    private Properties loadProperties() {
        try (InputStream inputStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(CONFIG_PATH)) {
            Properties loaded = new Properties();
            if (inputStream != null) {
                loaded.load(inputStream);
            }
            return loaded;
        } catch (IOException e) {
            throw new IllegalStateException("app.properties 설정 파일을 읽을 수 없습니다. 원인: " + e.getMessage(), e);
        }
    }
}
