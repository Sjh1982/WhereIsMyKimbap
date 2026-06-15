package com.kimbap.domain.order;

import java.time.LocalDateTime;

// 주문의 기본 상태, 주문 시간, 픽업 바코드 번호 총괄 관리
public class Order {
    private final Long id;
    private final Long userId;
    private final Long storeId;
    private final LocalDateTime createdAt;
    private final String pickupBarcode;
    private String status;

    public Order(Long id, Long userId, Long storeId, String pickupBarcode) {
        this.id = id;
        this.userId = userId;
        this.storeId = storeId;
        this.createdAt = LocalDateTime.now(); // 주문이 들어간 현재 시각 자동 기록
        this.pickupBarcode = pickupBarcode;
        this.status = "PENDING";              // 초기 상태는 '대기', "PICKED_UP"(완료), "CANCELED"(노쇼취소)
    }

    public Order(Long id, Long userId, Long storeId, LocalDateTime createdAt, String pickupBarcode, String status) {
        this.id = id;
        this.userId = userId;
        this.storeId = storeId;
        this.createdAt = createdAt;
        this.pickupBarcode = pickupBarcode;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getStoreId() { return storeId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getPickupBarcode() { return pickupBarcode; }
    public String getStatus() { return status; }

    // 30분 노쇼 스케줄러나 수동 픽업 시 상태를 변경하기 위한 비즈니스 메서드
    public void changeStatus(String status) {
        this.status = status;
    }
}
