package com.kimbap.domain.order;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public interface OrderRepository {
    void save(Order order);

    Optional<Order> findById(Long id);

    Optional<Order> findByPickupBarcode(String barcode); // 바코드 번호로 주문 검색 (수동 픽업용)

    List<Order> findAll();

    default List<Order> findByUserId(Long userId) {
        return findAll().stream()
                .filter(order -> order.getUserId().equals(userId))
                .collect(Collectors.toList());
    }
}
