package com.kimbap.domain.order;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryPaymentRepository implements PaymentRepository {
    private static final Map<Long, Payment> database = new ConcurrentHashMap<>();

    @Override
    public void save(Payment payment) {
        database.put(payment.getId(), payment);
    }

    @Override
    public Optional<Payment> findByOrderId(Long orderId) {
        return database.values().stream()
                .filter(payment -> payment.getOrderId().equals(orderId))
                .findFirst();
    }

    @Override
    public long nextId() {
        return database.keySet().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L) + 1L;
    }
}
