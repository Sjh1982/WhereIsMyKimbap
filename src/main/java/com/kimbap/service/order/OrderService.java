package com.kimbap.service.order;

import com.kimbap.domain.order.Order;
import java.util.List;

public interface OrderService {
    Order createOrder(Long userId, String paymentMethod);

    Order getOrderById(Long orderId);

    List<Order> getOrdersByUserId(Long userId);

    void pickupOrder(Long orderId);

    void cancelNoShowOrder(Long orderId);

    void checkAndCancelTimeoutOrders();
}
