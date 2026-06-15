package com.kimbap.service.store;

import com.kimbap.domain.inventory.InventoryRepository;
import com.kimbap.domain.store.Store;
import com.kimbap.domain.store.StoreRepository;

import java.util.Collections;
import java.util.Set;
import java.util.List;
import java.util.stream.Collectors;

// 하버사인 공식을 이용해 500m 이내 매장을 필터링하고 정렬
public class StoreServiceImpl implements StoreService {
    private final StoreRepository storeRepository;
    private final InventoryRepository inventoryRepository;

    public StoreServiceImpl(StoreRepository storeRepository, InventoryRepository inventoryRepository) {
        this.storeRepository = storeRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public List<Store> searchNearbyStores(Long productId, double userLat, double userLon) {
        Set<Long> stockedStoreIds = productId == null
                ? Collections.emptySet()
                : inventoryRepository.findStoreIdsByProductIdWithStock(productId);

        // DB에서 모든 매장 정보를 읽되, 재고 데이터는 상품 검색 시 한 번만 조회
        return storeRepository.findAll().stream()
                // productId가 없으면 주변 전체 편의점, 있으면 해당 상품 재고 보유 매장만 조회
                .filter(store -> productId == null || stockedStoreIds.contains(store.getId()))
                // 하버사인 공식을 사용하여 유저와 매장 사이의 실시간 거리 계산 후 0.5km(500m) 이내만 필터링
                .filter(store -> calculateDistance(userLat, userLon, store.getLatitude(), store.getLongitude()) <= 0.5)
                // 거리가 가까운 순서대로 오름차순 정렬
                .sorted((s1, s2) -> Double.compare(
                        calculateDistance(userLat, userLon, s1.getLatitude(), s1.getLongitude()),
                        calculateDistance(userLat, userLon, s2.getLatitude(), s2.getLongitude())
                ))
                .collect(Collectors.toList());
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double EARTH_RADIUS = 6371; // 지구 반지름
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS * c;
    }
}
