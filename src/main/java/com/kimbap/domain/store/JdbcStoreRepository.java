package com.kimbap.domain.store;

import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcStoreRepository implements StoreRepository {
    private final DatabaseConnectionManager connectionManager;

    public JdbcStoreRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(Store store) {
        String sql = """
                INSERT INTO stores (id, name, latitude, longitude)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    name = VALUES(name),
                    latitude = VALUES(latitude),
                    longitude = VALUES(longitude)
                """;
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, store.getId());
            statement.setString(2, store.getName());
            statement.setDouble(3, store.getLatitude());
            statement.setDouble(4, store.getLongitude());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("stores 저장 실패: id=" + store.getId(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public Optional<Store> findById(Long id) {
        String sql = "SELECT id, name, latitude, longitude FROM stores WHERE id = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapStore(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("stores 단건 조회 실패: id=" + id, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public List<Store> findAll() {
        String sql = "SELECT id, name, latitude, longitude FROM stores ORDER BY id";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Store> stores = new ArrayList<>();
            while (resultSet.next()) {
                stores.add(mapStore(resultSet));
            }
            return stores;
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("stores 전체 조회 실패", e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private Store mapStore(ResultSet resultSet) throws SQLException {
        return new Store(
                resultSet.getLong("id"),
                resultSet.getString("name"),
                resultSet.getDouble("latitude"),
                resultSet.getDouble("longitude")
        );
    }
}
