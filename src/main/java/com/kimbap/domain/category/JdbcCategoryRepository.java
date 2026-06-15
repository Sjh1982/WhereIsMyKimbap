package com.kimbap.domain.category;

import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCategoryRepository implements CategoryRepository {
    private final DatabaseConnectionManager connectionManager;

    public JdbcCategoryRepository(DatabaseConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void save(Category category) {
        String sql = """
                INSERT INTO categories (id, name)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE name = VALUES(name)
                """;
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, category.getId());
            statement.setString(2, category.getName());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("categories 저장 실패: id=" + category.getId(), e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public Optional<Category> findById(Long id) {
        String sql = "SELECT id, name FROM categories WHERE id = ?";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapCategory(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("categories 단건 조회 실패: id=" + id, e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    @Override
    public List<Category> findAll() {
        String sql = "SELECT id, name FROM categories ORDER BY id";
        Connection connection = connectionManager.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Category> categories = new ArrayList<>();
            while (resultSet.next()) {
                categories.add(mapCategory(resultSet));
            }
            return categories;
        } catch (SQLException e) {
            throw DatabaseConnectionManager.databaseException("categories 전체 조회 실패", e);
        } finally {
            connectionManager.releaseConnection(connection);
        }
    }

    private Category mapCategory(ResultSet resultSet) throws SQLException {
        return new Category(resultSet.getLong("id"), resultSet.getString("name"));
    }
}
