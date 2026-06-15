package com.kimbap.domain.user;

import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {
    private final DatabaseConnectionManager connectionManager;

    public JdbcUserRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(User user) {
        String sql = """
                INSERT INTO users (id, login_id, password, name, role_id)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    login_id = VALUES(login_id),
                    password = VALUES(password),
                    name = VALUES(name),
                    role_id = VALUES(role_id)
                """;
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, user.getId());
            statement.setString(2, user.getLoginId());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getName());
            statement.setLong(5, user.getRoleId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("users 저장 실패: loginId=" + user.getLoginId(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public Optional<User> findByLoginId(String loginId) {
        String sql = "SELECT id, login_id, password, name, role_id FROM users WHERE login_id = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, loginId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("users 로그인 ID 조회 실패: loginId=" + loginId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public boolean isEmpty() {
        String sql = "SELECT COUNT(*) AS count FROM users";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() && resultSet.getLong("count") == 0L;
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("users 데이터 존재 여부 조회 실패", e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getLong("id"),
                resultSet.getString("login_id"),
                resultSet.getString("password"),
                resultSet.getString("name"),
                resultSet.getLong("role_id")
        );
    }
}
