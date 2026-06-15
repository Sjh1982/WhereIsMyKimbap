package com.kimbap.domain.inventory;

import java.util.Objects;

public class InventoryId {
    private final Long storeId;
    private final Long productId;

    public InventoryId(Long storeId, Long productId) {
        this.storeId = storeId;
        this.productId = productId;
    }

    public Long getStoreId() {
        return storeId;
    }

    public Long getProductId() {
        return productId;
    }

    // 자바 Map 자료구조가 내부적으로 동일한 "가게+상품" 조합인지 비교할 떄 쓰는 필수 오버라이딩
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryId that = (InventoryId) o;
        return Objects.equals(storeId, that.storeId) && Objects.equals(productId, that.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(storeId, productId);
    }
}
