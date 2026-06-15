package com.kimbap.domain.cart;

// 장바구니 안에 담긴 '특정 상품과 그 수량' 정보
public class CartItem {
    private final Long id;          // 장바구니 아이템 고유 ID (PK)
    private final Long cartId;      // 부모 장바구니 ID (FK)
    private final Long productId;   // 담은 상품 ID (FK)
    private int quantity;           // 담은 수량

    public CartItem(Long id, Long cartId, Long productId, int quantity) {
        this.id = id;
        this.cartId = cartId;
        this.productId = productId;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public Long getCartId() { return cartId; }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }

    // 장바구니 안에서 수량을 추가하거나 줄일 때 사용
    public void changeQuantity(int quantity) {
        this.quantity = quantity;
    }
}
