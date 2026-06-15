package com.kimbap.domain.order;

public class OrderItem {
    private final Long id;              // 주문 아이템 ID
    private final Long orderId;         // 부모 주문 ID
    private final Long productId;       // 주문한 상품 ID
    private final int quantity;         // 주문 수량
    private final int orderedPrice;     // 주문 시점의 상품 단가 스냅샷

    public OrderItem(Long id, Long orderId, Long productId, int quantity, int orderedPrice) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.orderedPrice = orderedPrice;
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public int getOrderedPrice() { return orderedPrice; }
}
