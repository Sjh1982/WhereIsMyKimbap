package com.kimbap.domain.inventory;

import java.util.List;

public interface StoreProductJoinRepository {
    // 특정 점포의 ID를 넘기면 그 점포가 가진 전체 상품 정보와
    // 카테고리명, 실시간 재고 수량을 3중 조인하여 리스트로 반환
    List<StoreProductDetailsDto> findStoreProductDetails(Long storeId);
}
