package com.kimbap.service.cart;

import com.kimbap.domain.cart.CartItem;
import com.kimbap.domain.cart.Cart;
import java.util.List;
import java.util.Optional;

public interface CartService {
    // 특정 유저가 특정 편의점의 상품을 장바구니에 추가
    void addProductToCart(Long userId, Long storeId, Long productId, int quantity);

    // 특정 상품의 장바구니 수량을 최종 수량으로 동기화
    void setProductQuantity(Long userId, Long storeId, Long productId, int quantity);

    // 현재 유저의 장바구니에 담긴 전체 아이템 리스트 조회
    List<CartItem> getCartItems(Long userId);

    Optional<Cart> getCart(Long userId);

    // 결제가 완료되었거나 사용자가 취소했을 때 장바구니를 완전히 비움
    void clearCart(Long userId);
}
