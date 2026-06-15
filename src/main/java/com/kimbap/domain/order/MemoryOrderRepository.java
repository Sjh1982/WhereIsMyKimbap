package com.kimbap.domain.order;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryOrderRepository implements OrderRepository{
    private static final Map<Long, Order> database = new ConcurrentHashMap<>();

    @Override
    public void save(Order order) {
        database.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public Optional<Order> findByPickupBarcode(String barcode) {
        return database.values().stream()
                .filter(order -> order.getPickupBarcode().equals(barcode))
                .findFirst();
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(database.values());
    }
}
