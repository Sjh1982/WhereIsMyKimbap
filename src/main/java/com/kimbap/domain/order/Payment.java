package com.kimbap.domain.order;

import java.time.LocalDateTime;

// 주문에 결합된 결제 수단 및 정산 금액, 결제 일시를 기록
public class Payment {
    private final Long id;                  // 결제 고유 ID
    private final Long orderId;             // 연관된 주문 ID
    private final int amount;               // 총 결제 금액
    private final String paymentMethod;     // 결제 수단 (예: "CARD", "KAKAOPAY")
    private final LocalDateTime paidAt;     // 결제 일시
    private String status;
    private LocalDateTime refundedAt;

    public Payment(Long id, Long orderId, int amount, String paymentMethod) {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paidAt = LocalDateTime.now();
        this.status = "APPROVED";
    }

    public Payment(Long id, Long orderId, int amount, String paymentMethod, String status,
                   LocalDateTime paidAt, LocalDateTime refundedAt) {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.paidAt = paidAt;
        this.refundedAt = refundedAt;
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public int getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public String getStatus() { return status; }
    public LocalDateTime getRefundedAt() { return refundedAt; }

    public void refund() {
        this.status = "REFUNDED";
        this.refundedAt = LocalDateTime.now();
    }
}
