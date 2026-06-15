package com.kimbap.domain.order;

import java.util.Optional;

public interface PaymentRepository {
    void save(Payment payment);

    Optional<Payment> findByOrderId(Long orderId);

    long nextId();
}
