package com.kimbap.domain.inventory;

public class Inventory {
    private final InventoryId id;
    private int strockCount;

    public Inventory(InventoryId id, int strockCount) {
        this.id = id;
        this.strockCount = strockCount;
    }

    public InventoryId getId() { return id; }
    public int getStockCount() { return strockCount; }

    // 재고 차감 및 복귀(환불)을 위한 핵심 비즈니스 메서드
    public void changeStock(int amount) {
        this.strockCount += amount;
    }
}
