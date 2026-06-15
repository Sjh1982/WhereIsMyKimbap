package com.kimbap.domain.order;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

// 메모리 가상 DB에 저장하고 조회하는 물리적 열할만 전담
public class MemoryOrderItemRepository implements OrderItemRepository{
    // 주문 상세 아이템을 보관하는 가상 DB 공간
    private static final Map<Long, OrderItem> database = new ConcurrentHashMap<>();

    @Override
    public void save(OrderItem orderItem) {
        database.put(orderItem.getId(), orderItem);
    }

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        // 자바 Stream API를 활용해 요청된 주문 ID(orderId)에 속한 상세 상품들만 필터링해서 반환
        return database.values().stream()
                .filter(item -> item.getOrderId().equals(orderId))
                .collect(Collectors.toList());
    }

    @Override
    public long nextId() {
        return database.keySet().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L) + 1L;
    }
}
