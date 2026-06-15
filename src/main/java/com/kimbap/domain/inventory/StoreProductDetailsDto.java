package com.kimbap.domain.inventory;

// 화면에 [상품명, 가격, 카테고리명, 실시간 재고]를 한방에 보여주기 위한 데이터 배달 역할을 함
public class StoreProductDetailsDto {
    private final String productName;
    private final int price;
    private final String categoryName;
    private final int stockCount;

    public StoreProductDetailsDto(String productName, int price, String categoryName, int stockCount) {
        this.productName = productName;
        this.price = price;
        this.categoryName = categoryName;
        this.stockCount = stockCount;
    }

    public String getProductName() { return productName; }
    public int getPrice() { return price; }
    public String getCategoryName() { return categoryName; }
    public int getStockCount() { return stockCount; }
}
