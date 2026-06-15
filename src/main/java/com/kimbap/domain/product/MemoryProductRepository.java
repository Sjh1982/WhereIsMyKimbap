package com.kimbap.domain.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class MemoryProductRepository implements ProductRepository{
    private static final Map<Long, Product> database = new ConcurrentHashMap<>();

    @Override
    public void save(Product product) {
        database.put(product.getId(), product);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(database.values());
    }

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        // 자바 Stream API를 활용하여 고속 필터링 (Pandas와 유사한 연산)
        return database.values().stream()
                .filter(product -> product.getCategoryId().equals(categoryId))
                .collect(Collectors.toList());
    }
}
