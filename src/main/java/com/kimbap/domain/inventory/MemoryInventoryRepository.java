package com.kimbap.domain.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryInventoryRepository implements InventoryRepository{
    private static final Map<InventoryId, Inventory> database = new ConcurrentHashMap<>();

    @Override
    public void save(Inventory inventory) {
        database.put(inventory.getId(), inventory);
    }

    @Override
    public Optional<Inventory> findById(InventoryId id) {
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public List<Inventory> findAll() {
        return new ArrayList<>(database.values());
    }
}
