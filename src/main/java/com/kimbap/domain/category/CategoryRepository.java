package com.kimbap.domain.category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    void save(Category category);

    Optional<Category> findById(Long id);

    List<Category> findAll();
}
