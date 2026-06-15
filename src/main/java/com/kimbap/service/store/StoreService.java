package com.kimbap.service.store;

import com.kimbap.domain.store.Store;
import java.util.List;

public interface StoreService {
    // 유저의 현재 위도/경도와 찾고자 하는 상품 ID를 받아
    // 반경 500m 이내의 재고가 있는 매장 Top3를 거리순으로 정렬하여 반환
    List<Store> searchNearbyStores(Long productId, double userLat, double userLon);
}
