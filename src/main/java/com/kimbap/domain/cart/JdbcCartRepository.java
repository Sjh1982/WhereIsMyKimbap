package com.kimbap.domain.cart;

import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcCartRepository implements CartRepository {
    private final DatabaseConnectionManager connectionManager;

    public JdbcCartRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(Cart cart) {
        String sql = """
                INSERT INTO carts (id, user_id, store_id)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    user_id = VALUES(user_id),
                    store_id = VALUES(store_id)
                """;
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, cart.getId());
            statement.setLong(2, cart.getUserId());
            statement.setLong(3, cart.getStoreId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("carts 저장 실패: id=" + cart.getId() + ", userId=" + cart.getUserId(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public Optional<Cart> findByUserId(Long userId) {
        String sql = "SELECT id, user_id, store_id FROM carts WHERE user_id = ? ORDER BY id LIMIT 1";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapCart(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("carts 사용자별 조회 실패: userId=" + userId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM carts WHERE id = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("carts 삭제 실패: id=" + id, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private Cart mapCart(ResultSet resultSet) throws SQLException {
        return new Cart(
                resultSet.getLong("id"),
                resultSet.getLong("user_id"),
                resultSet.getLong("store_id")
        );
    }
}
