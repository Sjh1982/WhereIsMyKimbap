package com.kimbap.domain.category;

import com.kimbap.domain.category.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryCategoryRepository implements CategoryRepository{
    private static final Map<Long, Category> database = new ConcurrentHashMap<>();

    @Override
    public void save(Category category) {
        database.put(category.getId(), category);
    }

    @Override
    public Optional<Category> findById(Long id) {
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(database.values());
    }
}
