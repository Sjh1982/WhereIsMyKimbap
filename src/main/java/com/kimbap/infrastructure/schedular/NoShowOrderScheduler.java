package com.kimbap.infrastructure.schedular;

import com.kimbap.service.order.OrderService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class NoShowOrderScheduler {
    private final OrderService orderService;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public NoShowOrderScheduler(OrderService orderService) {
        this.orderService = orderService;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(
                orderService::checkAndCancelTimeoutOrders,
                10,
                10,
                TimeUnit.SECONDS
        );
    }
}
