package com.kimbap.domain.order;

import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcOrderRepository implements OrderRepository {
    private final DatabaseConnectionManager connectionManager;

    public JdbcOrderRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(Order order) {
        String sql = """
                INSERT INTO orders (id, user_id, store_id, created_at, pickup_barcode, status)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    user_id = VALUES(user_id),
                    store_id = VALUES(store_id),
                    created_at = VALUES(created_at),
                    pickup_barcode = VALUES(pickup_barcode),
                    status = VALUES(status)
                """;
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, order.getId());
            statement.setLong(2, order.getUserId());
            statement.setLong(3, order.getStoreId());
            statement.setTimestamp(4, Timestamp.valueOf(order.getCreatedAt()));
            statement.setString(5, order.getPickupBarcode());
            statement.setString(6, order.getStatus());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("orders 저장 실패: id=" + order.getId() + ", status=" + order.getStatus(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public Optional<Order> findById(Long id) {
        String sql = "SELECT id, user_id, store_id, created_at, pickup_barcode, status FROM orders WHERE id = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapOrder(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("orders 단건 조회 실패: id=" + id, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public Optional<Order> findByPickupBarcode(String barcode) {
        String sql = "SELECT id, user_id, store_id, created_at, pickup_barcode, status FROM orders WHERE pickup_barcode = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, barcode);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapOrder(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("orders 바코드 조회 실패: barcode=" + barcode, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public List<Order> findAll() {
        String sql = "SELECT id, user_id, store_id, created_at, pickup_barcode, status FROM orders ORDER BY id";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Order> orders = new ArrayList<>();
            while (resultSet.next()) {
                orders.add(mapOrder(resultSet));
            }
            return orders;
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("orders 전체 조회 실패", e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        String sql = "SELECT id, user_id, store_id, created_at, pickup_barcode, status FROM orders WHERE user_id = ? ORDER BY created_at DESC, id DESC";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Order> orders = new ArrayList<>();
                while (resultSet.next()) {
                    orders.add(mapOrder(resultSet));
                }
                return orders;
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("orders 사용자별 조회 실패: userId=" + userId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private Order mapOrder(ResultSet resultSet) throws SQLException {
        return new Order(
                resultSet.getLong("id"),
                resultSet.getLong("user_id"),
                resultSet.getLong("store_id"),
                resultSet.getTimestamp("created_at").toLocalDateTime(),
                resultSet.getString("pickup_barcode"),
                resultSet.getString("status")
        );
    }
}
