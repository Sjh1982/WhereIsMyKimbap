package com.kimbap.domain.inventory;

import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

public class JdbcInventoryRepository implements InventoryRepository {
    private final DatabaseConnectionManager connectionManager;

    public JdbcInventoryRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(Inventory inventory) {
        String sql = """
                INSERT INTO inventories (store_id, product_id, stock_count)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE stock_count = VALUES(stock_count)
                """;
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, inventory.getId().getStoreId());
            statement.setLong(2, inventory.getId().getProductId());
            statement.setInt(3, inventory.getStockCount());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException(
                    "inventories 저장 실패: storeId=" + inventory.getId().getStoreId() + ", productId=" + inventory.getId().getProductId(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public Optional<Inventory> findById(InventoryId id) {
        String sql = "SELECT store_id, product_id, stock_count FROM inventories WHERE store_id = ? AND product_id = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id.getStoreId());
            statement.setLong(2, id.getProductId());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapInventory(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("inventories 단건 조회 실패: storeId=" + id.getStoreId() + ", productId=" + id.getProductId(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public List<Inventory> findAll() {
        String sql = "SELECT store_id, product_id, stock_count FROM inventories ORDER BY store_id, product_id";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Inventory> inventories = new ArrayList<>();
            while (resultSet.next()) {
                inventories.add(mapInventory(resultSet));
            }
            return inventories;
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("inventories 전체 조회 실패", e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public List<Inventory> findByStoreId(Long storeId) {
        String sql = "SELECT store_id, product_id, stock_count FROM inventories WHERE store_id = ? ORDER BY product_id";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, storeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Inventory> inventories = new ArrayList<>();
                while (resultSet.next()) {
                    inventories.add(mapInventory(resultSet));
                }
                return inventories;
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("inventories 매장별 조회 실패: storeId=" + storeId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public Set<Long> findStoreIdsByProductIdWithStock(Long productId) {
        String sql = "SELECT store_id FROM inventories WHERE product_id = ? AND stock_count > 0";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                Set<Long> storeIds = new HashSet<>();
                while (resultSet.next()) {
                    storeIds.add(resultSet.getLong("store_id"));
                }
                return storeIds;
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("inventories 상품 재고 보유 매장 조회 실패: productId=" + productId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private Inventory mapInventory(ResultSet resultSet) throws SQLException {
        return new Inventory(
                new InventoryId(resultSet.getLong("store_id"), resultSet.getLong("product_id")),
                resultSet.getInt("stock_count")
        );
    }
}
