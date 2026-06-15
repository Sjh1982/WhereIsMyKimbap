package com.kimbap.domain.cart;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class MemoryCartItemRepository implements CartItemRepository{
    private static final Map<Long, CartItem> database = new ConcurrentHashMap<>();

    @Override
    public void save(CartItem cartItem) {
        database.put(cartItem.getId(), cartItem);
    }

    @Override
    public List<CartItem> findByCartId(Long cartId) {
        return database.values().stream()
                .filter(item -> item.getCartId().equals(cartId))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteByCartIdAndProductId(Long cartId, Long productId) {
        database.values().removeIf(item -> item.getCartId().equals(cartId)
                && item.getProductId().equals(productId));
    }

    @Override
    public void deleteByCartId(Long cartId) {
        // 해당 장바구니에 속한 아이템들의 키를 찾아 가상 DB에서 완전히 걷어냄
        database.values().removeIf(item -> item.getCartId().equals(cartId));
    }

    @Override
    public long nextId() {
        return database.keySet().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L) + 1L;
    }
}
