package com.kimbap.domain.cart;

import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcCartItemRepository implements CartItemRepository {
    private final DatabaseConnectionManager connectionManager;

    public JdbcCartItemRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(CartItem cartItem) {
        String sql = """
                INSERT INTO cart_items (id, cart_id, product_id, quantity)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    cart_id = VALUES(cart_id),
                    product_id = VALUES(product_id),
                    quantity = VALUES(quantity)
                """;
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, cartItem.getId());
            statement.setLong(2, cartItem.getCartId());
            statement.setLong(3, cartItem.getProductId());
            statement.setInt(4, cartItem.getQuantity());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("cart_items 저장 실패: id=" + cartItem.getId() + ", cartId=" + cartItem.getCartId(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public List<CartItem> findByCartId(Long cartId) {
        String sql = "SELECT id, cart_id, product_id, quantity FROM cart_items WHERE cart_id = ? ORDER BY id";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, cartId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<CartItem> cartItems = new ArrayList<>();
                while (resultSet.next()) {
                    cartItems.add(mapCartItem(resultSet));
                }
                return cartItems;
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("cart_items 장바구니별 조회 실패: cartId=" + cartId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public void deleteByCartIdAndProductId(Long cartId, Long productId) {
        String sql = "DELETE FROM cart_items WHERE cart_id = ? AND product_id = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, cartId);
            statement.setLong(2, productId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("cart_items 상품별 삭제 실패: cartId=" + cartId + ", productId=" + productId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public void deleteByCartId(Long cartId) {
        String sql = "DELETE FROM cart_items WHERE cart_id = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, cartId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("cart_items 장바구니별 삭제 실패: cartId=" + cartId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public long nextId() {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 AS next_id FROM cart_items";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getLong("next_id");
            }
            return 1L;
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("cart_items 다음 ID 조회 실패", e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private CartItem mapCartItem(ResultSet resultSet) throws SQLException {
        return new CartItem(
                resultSet.getLong("id"),
                resultSet.getLong("cart_id"),
                resultSet.getLong("product_id"),
                resultSet.getInt("quantity")
        );
    }
}
