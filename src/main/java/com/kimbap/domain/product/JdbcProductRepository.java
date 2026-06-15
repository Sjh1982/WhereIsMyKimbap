package com.kimbap.domain.product;

import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcProductRepository implements ProductRepository {
    private final DatabaseConnectionManager connectionManager;

    public JdbcProductRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(Product product) {
        String sql = """
                INSERT INTO products (id, name, price, image_url, category_id)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    name = VALUES(name),
                    price = VALUES(price),
                    image_url = VALUES(image_url),
                    category_id = VALUES(category_id)
                """;
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, product.getId());
            statement.setString(2, product.getName());
            statement.setInt(3, product.getPrice());
            statement.setString(4, product.getImageUrl());
            statement.setLong(5, product.getCategoryId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("products 저장 실패: id=" + product.getId() + ", categoryId=" + product.getCategoryId(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public Optional<Product> findById(Long id) {
        String sql = "SELECT id, name, price, image_url, category_id FROM products WHERE id = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapProduct(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("products 단건 조회 실패: id=" + id, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT id, name, price, image_url, category_id FROM products ORDER BY id";
        return findBySql(sql);
    }

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        String sql = "SELECT id, name, price, image_url, category_id FROM products WHERE category_id = ? ORDER BY id";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, categoryId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapProducts(resultSet);
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("products 카테고리 조회 실패: categoryId=" + categoryId, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private List<Product> findBySql(String sql) {
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapProducts(resultSet);
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("products 전체 조회 실패", e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private List<Product> mapProducts(ResultSet resultSet) throws SQLException {
        List<Product> products = new ArrayList<>();
        while (resultSet.next()) {
            products.add(mapProduct(resultSet));
        }
        return products;
    }

    private Product mapProduct(ResultSet resultSet) throws SQLException {
        return new Product(
                resultSet.getLong("id"),
                resultSet.getString("name"),
                resultSet.getInt("price"),
                resultSet.getString("image_url"),
                resultSet.getLong("category_id")
        );
    }
}
