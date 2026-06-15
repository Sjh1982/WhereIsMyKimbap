package com.kimbap.domain.cart;

// 특정 사용자(userId)와 점포(storeId) 연결 정보만 관리
public class Cart {
    private final Long id;        // 장바구니 고유 ID
    private final Long userId;    // 소유자 회원 ID
    private final Long storeId;   // 상품을 담은 대상 점포 ID

    public Cart(Long id, Long userId, Long storeId) {
        this.id = id;
        this.userId = userId;
        this.storeId = storeId;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getStoreId() { return storeId; }
}
