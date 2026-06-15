package com.kimbap.domain.category;

// 카테고리의 식별 정보와 이름만 보관
public class Category {
    private final Long id;
    private final String name;

    public Category(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
