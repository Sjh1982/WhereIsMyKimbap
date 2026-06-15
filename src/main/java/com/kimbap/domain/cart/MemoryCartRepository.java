package com.kimbap.domain.cart;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryCartRepository implements CartRepository{
    private static final Map<Long, Cart> database = new ConcurrentHashMap<>();

    @Override
    public void save(Cart cart) {
        database.put(cart.getId(), cart);
    }

    @Override
    public Optional<Cart> findByUserId(Long userId) {
        return database.values().stream()
                .filter(cart -> cart.getUserId().equals(userId))
                .findFirst();
    }

    @Override
    public void deleteById(Long id) {
        database.remove(id);
    }
}
