package com.kimbap.domain.inventory;

import com.kimbap.domain.category.CategoryRepository;
import com.kimbap.domain.product.ProductRepository;

import java.util.List;
import java.util.stream.Collectors;

public class MemoryStoreProductJoinRepository implements StoreProductJoinRepository{
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public MemoryStoreProductJoinRepository(InventoryRepository inventoryRepository, ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<StoreProductDetailsDto> findStoreProductDetails(Long storeId) {
        // 1. 전체 재고 데이터 중 '요청된 storeId'에 해당하는 데이터 필터링
        return inventoryRepository.findAll().stream()
                .filter(inv -> inv.getId().getStoreId().equals(storeId))
                .map(inv -> {
                    // 2. product_id를 이용해 상품 마스터 정보를 조인(Find)
                    var product = productRepository.findById(inv.getId().getProductId())
                            .orElseThrow(() -> new IllegalStateException("상품 마스터 데이터가 존재하지 않습니다."));

                    // 3. category_id를 이용해 카테고리명을 조인(Find)
                    var category = categoryRepository.findById(product.getCategoryId())
                            .orElseThrow(() -> new IllegalStateException("카테고리 마스터 데이터가 존재하지 않습니다."));

                    // 4. 조인된 결과물들을 하나의 Dto 그릇에 담아 반환
                    return new StoreProductDetailsDto(
                            product.getName(),
                            product.getPrice(),
                            category.getName(),
                            inv.getStockCount()
                    );
                })
                .collect(Collectors.toList());
    }
}
