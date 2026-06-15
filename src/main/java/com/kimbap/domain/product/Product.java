package com.kimbap.domain.product;

public class Product {
    private final Long id;
    private final String name;
    private final int price;
    private final String imageUrl;
    private final long categoryId;

    public Product(Long id, String name, int price, String imageUrl, Long categoryId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.categoryId = categoryId;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public Long getCategoryId() { return categoryId; }
}
