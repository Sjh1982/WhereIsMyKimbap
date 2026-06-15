package com.kimbap.domain.cart;

import java.util.List;

public interface CartItemRepository {
    void save(CartItem cartItem);

    List<CartItem> findByCartId(Long cartId); // 하나의 장바구니에 담긴 아이템 전체 조회

    void deleteByCartIdAndProductId(Long cartId, Long productId);

    void deleteByCartId(Long cartId);         // 장바구니 비우기용 일괄 삭제

    long nextId();
}
