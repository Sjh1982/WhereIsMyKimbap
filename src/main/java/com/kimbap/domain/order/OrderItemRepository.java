package com.kimbap.domain.order;

import java.util.List;

public interface OrderItemRepository {
    void save(OrderItem orderItem);

    List<OrderItem> findByOrderId(Long orderId); // 특정 주문에 속한 상세 아이템 리스트 조회

    long nextId();
}
