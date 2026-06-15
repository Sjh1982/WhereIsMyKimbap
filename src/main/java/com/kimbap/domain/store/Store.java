package com.kimbap.domain.store;

/* 편의점 고유의 '위치 및 가맹점 정보' 보관 */
public class Store {
    private final Long id;
    private final String name;
    private final double latitude;
    private final double longitude;

    public Store(Long id, String name, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    @Override
    public String toString() {
        return "Store{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                '}';
    }
}
