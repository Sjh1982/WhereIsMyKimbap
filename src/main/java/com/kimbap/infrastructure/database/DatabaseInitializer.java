package com.kimbap.infrastructure.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final String DEFAULT_SCHEMA_PATH = "schema.sql";

    private final DatabaseConnectionManager connectionManager;

    public DatabaseInitializer(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public void initialize() {
        String schemaSql = loadSchemaSql();
        Connection connection = connectionManager.getConnection();
        try (Statement statement = connection.createStatement()) {
            for (String sql : schemaSql.split(";")) {
                String trimmedSql = sql.trim();
                if (!trimmedSql.isEmpty()) {
                    statement.execute(trimmedSql);
                }
            }
            ensureUserTableColumns(connection);
            System.out.println("✅ [DB] schema.sql 기준 테이블 초기화 완료");
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("schema.sql 실행 중 오류가 발생했습니다. SQL 문법, DB 권한, 외래키 순서를 확인하세요.", e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private void ensureUserTableColumns(Connection connection) throws SQLException {
        addColumnIfMissing(connection, "users", "login_id", "login_id VARCHAR(100)");
        addColumnIfMissing(connection, "users", "password", "password VARCHAR(100)");
        addColumnIfMissing(connection, "users", "role_id", "role_id BIGINT");

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("UPDATE users SET login_id = COALESCE(login_id, CONCAT('user', id)) WHERE login_id IS NULL");
            statement.executeUpdate("UPDATE users SET password = COALESCE(password, '1234') WHERE password IS NULL");
            statement.executeUpdate("UPDATE users SET name = COALESCE(name, '기본 사용자') WHERE name IS NULL");
            statement.executeUpdate("UPDATE users SET role_id = COALESCE(role_id, 1) WHERE role_id IS NULL");
        }
    }

    private void addColumnIfMissing(Connection connection, String tableName, String columnName, String columnDefinition) throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();
        try (ResultSet columns = metaData.getColumns(null, null, tableName, columnName)) {
            if (columns.next()) {
                return;
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("ALTER TABLE " + tableName + " ADD COLUMN " + columnDefinition);
        }
    }

    private String loadSchemaSql() {
        try (InputStream inputStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(DEFAULT_SCHEMA_PATH)) {
            if (inputStream == null) {
                throw new IllegalStateException("스키마 파일을 찾을 수 없습니다: src/main/resources/" + DEFAULT_SCHEMA_PATH);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("스키마 파일을 읽을 수 없습니다: src/main/resources/" + DEFAULT_SCHEMA_PATH + " 원인: " + e.getMessage(), e);
        }
    }
}
