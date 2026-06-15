package com.kimbap.domain.cart;

import java.util.Optional;

public interface CartRepository {
    void save(Cart cart);

    Optional<Cart> findByUserId(Long userId); // 유저 ID로 장바구니 찾기

    void deleteById(Long id);                 // 결제 완료 시 장바구니 비우기용
}
