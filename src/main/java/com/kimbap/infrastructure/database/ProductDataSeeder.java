package com.kimbap.infrastructure.database;

import com.kimbap.domain.inventory.Inventory;
import com.kimbap.domain.inventory.InventoryId;
import com.kimbap.domain.inventory.InventoryRepository;
import com.kimbap.domain.product.Product;
import com.kimbap.domain.product.ProductRepository;
import com.kimbap.domain.store.Store;
import com.kimbap.domain.store.StoreRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ProductDataSeeder {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final StoreRepository storeRepository;
    private final ConvenienceProductCatalog productCatalog = new ConvenienceProductCatalog();

    // 상품 풀 분리 (일반 필수 100종 / 특이 50종)
    private final List<Product> normalProducts = new ArrayList<>();
    private final List<Product> rareProducts = new ArrayList<>();

    public ProductDataSeeder(ProductRepository productRepository,
                             InventoryRepository inventoryRepository,
                             StoreRepository storeRepository) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.storeRepository = storeRepository;
    }

    public void seedLargeScaleInventory() {
        if (!productRepository.findAll().isEmpty() && !inventoryRepository.findAll().isEmpty()) {
            System.out.println("📦 [Seeder] 상품/재고 데이터가 이미 존재하여 재시딩을 생략합니다.");
            return;
        }

        normalProducts.clear();
        rareProducts.clear();
        generateProductPools();
        distributeTargetedStockToStores();
    }

    // 1. 실제 편의점 상품군에 가까운 일반 상품 + 특이 상품 마스터 빌드
    private void generateProductPools() {
        int pIdCounter = 1;
        for (ConvenienceProductCatalog.ProductSpec spec : productCatalog.normalProducts()) {
            long pId = 2000L + pIdCounter;
            Product p = new Product(pId, spec.name(), spec.price(), "", 1L);
            productRepository.save(p);
            normalProducts.add(p);
            pIdCounter++;
        }

        int rareCounter = 1;
        for (ConvenienceProductCatalog.ProductSpec spec : productCatalog.rareProducts()) {
            long pId = 5000L + rareCounter;
            Product p = new Product(pId, spec.name(), spec.price(), "", 1L);
            productRepository.save(p);
            rareProducts.add(p);
            rareCounter++;
        }
        System.out.println("📦 [Seeder] 마스터 데이터 풀 재설정 (일반: " + normalProducts.size() + "개 / 특이: " + rareProducts.size() + "개)");
    }

    // 2. 전 매장에 [일반 상품 전원 투입] + [특이 상품 일부 추첨] 배치
    private void distributeTargetedStockToStores() {
        List<Store> loadedStores = storeRepository.findAll();
        Random rand = new Random();
        int totalSeededCount = 0;

        for (Store s : loadedStores) {
            List<Product> storeFinalLineup = new ArrayList<>();

            // Rule 1. 일반 상품은 어떤 매장이든 '예외 없이 전부 다' 고정 추가
            storeFinalLineup.addAll(normalProducts);

            // Rule 2. 특이 상품은 매장명 기반으로 고정 추첨하여 프론트 화면과 백엔드 재고를 동기화
            int seed = s.getName().chars().sum();
            int rareTargetCount = Math.min(20, rareProducts.size());
            int selectedRareCount = 0;
            for (int i = 0; i < rareProducts.size() && selectedRareCount < rareTargetCount; i++) {
                if ((i + seed) % 5 == 0 || (i * seed) % 3 == 1) {
                    storeFinalLineup.add(rareProducts.get(i));
                    selectedRareCount++;
                }
            }
            for (int i = 0; i < rareProducts.size() && selectedRareCount < rareTargetCount; i++) {
                Product fallbackRare = rareProducts.get(i);
                if (!storeFinalLineup.contains(fallbackRare)) {
                    storeFinalLineup.add(fallbackRare);
                    selectedRareCount++;
                }
            }

            // Rule 3. 최종 빌드된 120종의 상품 세트에 실재고 분배
            for (Product p : storeFinalLineup) {
                int stockQty = 2 + rand.nextInt(10); // 최소 2개 이상 배치 보장
                inventoryRepository.save(new Inventory(new InventoryId(s.getId(), p.getId()), stockQty));
                totalSeededCount++;
            }
        }
        System.out.println("🏢 [Seeder 완] 전 매장에 [공통 일반 상품 + 매장별 특이 상품] 배치 완료.");
        System.out.println("🏢 [Seeder 완] 총 가상 분산 인벤토리 카운트: " + totalSeededCount + "건 동기화 완료.");
    }
}
