package com.kimbap.domain.order;

import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public class JdbcPaymentRepository implements PaymentRepository {
    private final DatabaseConnectionManager connectionManager;

    public JdbcPaymentRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(Payment payment) {
        String sql = """
                INSERT INTO payments (id, order_id, amount, payment_method, status, paid_at, refunded_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    order_id = VALUES(order_id),
                    amount = VALUES(amount),
                    payment_method = VALUES(payment_method),
                    status = VALUES(status),
                    paid_at = VALUES(paid_at),
                    refunded_at = VALUES(refunded_at)
                """;
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, payment.getId());
            statement.setLong(2, payment.getOrderId());
            statement.setInt(3, payment.getAmount());
            statement.setString(4, payment.getPaymentMethod());
            statement.setString(5, payment.getStatus());
            statement.setTimestamp(6, Timestamp.valueOf(payment.getPaidAt()));
            if (payment.getRefundedAt() == null) {
                statement.setTimestamp(7, null);
            } else {
                statement.setTimestamp(7, Timestamp.valueOf(payment.getRefundedAt()));
            }
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("payments 저장 실패: orderId=" + payment.getOrderId(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public Optional<Payment> findByOrderId(Long orderId) {
        String sql = "SELECT id, order_id, amount, payment_method, status, paid_at, refunded_at FROM payments WHERE order_id = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Timestamp refundedAt = resultSet.getTimestamp("refunded_at");
                    return Optional.of(new Payment(
                            resultSet.getLong("id"),
                            resultSet.getLong("order_id"),
                            resultSet.getInt("amount"),
                            resultSet.getString("payment_method"),
                            resultSet.getString("status"),
                            resultSet.getTimestamp("paid_at").toLocalDateTime(),
                            refundedAt == null ? null : refundedAt.toLocalDateTime()
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("payments 주문별 조회 실패: orderId=" + orderId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public long nextId() {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 AS next_id FROM payments";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getLong("next_id");
            }
            return 1L;
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("payments 다음 ID 조회 실패", e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }
}
