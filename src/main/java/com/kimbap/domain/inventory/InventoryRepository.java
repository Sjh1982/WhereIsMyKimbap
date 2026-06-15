package com.kimbap.domain.inventory;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public interface InventoryRepository {
    void save(Inventory inventory);

    Optional<Inventory> findById(InventoryId id);

    List<Inventory> findAll();

    default List<Inventory> findByStoreId(Long storeId) {
        return findAll().stream()
                .filter(inventory -> inventory.getId().getStoreId().equals(storeId))
                .collect(Collectors.toList());
    }

    default Set<Long> findStoreIdsByProductIdWithStock(Long productId) {
        return findAll().stream()
                .filter(inventory -> inventory.getId().getProductId().equals(productId)
                        && inventory.getStockCount() > 0)
                .map(inventory -> inventory.getId().getStoreId())
                .collect(Collectors.toSet());
    }
}
