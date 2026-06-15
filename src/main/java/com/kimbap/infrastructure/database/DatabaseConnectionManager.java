package com.kimbap.infrastructure.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnectionManager {
    private static final String DEFAULT_PROPERTIES_PATH = "db.properties";

    private final String url;
    private final String user;
    private final String password;
    private final ThreadLocal<Connection> transactionConnection = new ThreadLocal<>();

    public DatabaseConnectionManager() {
        this(DEFAULT_PROPERTIES_PATH);
    }

    public DatabaseConnectionManager(String propertiesPath) {
        Properties properties = loadProperties(propertiesPath);
        this.url = required(properties, "db.url", propertiesPath);
        this.user = required(properties, "db.user", propertiesPath);
        this.password = required(properties, "db.password", propertiesPath);
    }

    public Connection getConnection() {
        Connection current = transactionConnection.get();
        if (current != null) {
            return current;
        }

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw databaseException("MySQL 연결에 실패했습니다. db.properties의 db.url/db.user/db.password와 MySQL 서버 상태를 확인하세요. url=" + url + ", user=" + user, e);
        }
    }

    public void releaseConnection(Connection connection) {
        if (connection == null || connection == transactionConnection.get()) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException e) {
            throw databaseException("MySQL 연결 반환 중 오류가 발생했습니다.", e);
        }
    }

    public void beginTransaction() {
        if (transactionConnection.get() != null) {
            throw new IllegalStateException("이미 진행 중인 DB 트랜잭션이 있습니다.");
        }
        Connection connection = getConnection();
        try {
            connection.setAutoCommit(false);
            transactionConnection.set(connection);
        } catch (SQLException e) {
            releaseConnection(connection);
            throw databaseException("DB 트랜잭션 시작에 실패했습니다.", e);
        }
    }

    public void commitTransaction() {
        Connection connection = transactionConnection.get();
        if (connection == null) {
            return;
        }
        try {
            connection.commit();
        } catch (SQLException e) {
            throw databaseException("DB 트랜잭션 커밋에 실패했습니다.", e);
        } finally {
            closeTransactionConnection(connection);
        }
    }

    public void rollbackTransaction() {
        Connection connection = transactionConnection.get();
        if (connection == null) {
            return;
        }
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw databaseException("DB 트랜잭션 롤백에 실패했습니다.", e);
        } finally {
            closeTransactionConnection(connection);
        }
    }

    public boolean isTransactionActive() {
        return transactionConnection.get() != null;
    }

    public static IllegalStateException databaseException(String message, Exception cause) {
        return new IllegalStateException(message + " 원인: " + cause.getMessage(), cause);
    }

    private Properties loadProperties(String propertiesPath) {
        try (InputStream inputStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(propertiesPath)) {
            if (inputStream == null) {
                throw new IllegalStateException("DB 설정 파일을 찾을 수 없습니다: src/main/resources/" + propertiesPath);
            }
            Properties properties = new Properties();
            properties.load(inputStream);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("DB 설정 파일을 읽을 수 없습니다: src/main/resources/" + propertiesPath + " 원인: " + e.getMessage(), e);
        }
    }

    private String required(Properties properties, String key, String propertiesPath) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("DB 설정 누락: " + key + " 값을 src/main/resources/" + propertiesPath + "에 설정하세요.");
        }
        return value.trim();
    }

    private void closeTransactionConnection(Connection connection) {
        transactionConnection.remove();
        try {
            connection.setAutoCommit(true);
            connection.close();
        } catch (SQLException e) {
            throw databaseException("DB 트랜잭션 연결 종료 중 오류가 발생했습니다.", e);
        }
    }
}
