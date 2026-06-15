package com.kimbap.domain.order;

import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcOrderItemRepository implements OrderItemRepository {
    private final DatabaseConnectionManager connectionManager;

    public JdbcOrderItemRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(OrderItem orderItem) {
        String sql = """
                INSERT INTO order_items (id, order_id, product_id, quantity, ordered_price)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    order_id = VALUES(order_id),
                    product_id = VALUES(product_id),
                    quantity = VALUES(quantity),
                    ordered_price = VALUES(ordered_price)
                """;
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderItem.getId());
            statement.setLong(2, orderItem.getOrderId());
            statement.setLong(3, orderItem.getProductId());
            statement.setInt(4, orderItem.getQuantity());
            statement.setInt(5, orderItem.getOrderedPrice());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("order_items 저장 실패: id=" + orderItem.getId() + ", orderId=" + orderItem.getOrderId(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        String sql = "SELECT id, order_id, product_id, quantity, ordered_price FROM order_items WHERE order_id = ? ORDER BY id";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<OrderItem> orderItems = new ArrayList<>();
                while (resultSet.next()) {
                    orderItems.add(mapOrderItem(resultSet));
                }
                return orderItems;
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("order_items 주문별 조회 실패: orderId=" + orderId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public long nextId() {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 AS next_id FROM order_items";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getLong("next_id");
            }
            return 1L;
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("order_items 다음 ID 조회 실패", e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private OrderItem mapOrderItem(ResultSet resultSet) throws SQLException {
        return new OrderItem(
                resultSet.getLong("id"),
                resultSet.getLong("order_id"),
                resultSet.getLong("product_id"),
                resultSet.getInt("quantity"),
                resultSet.getInt("ordered_price")
        );
    }
}
