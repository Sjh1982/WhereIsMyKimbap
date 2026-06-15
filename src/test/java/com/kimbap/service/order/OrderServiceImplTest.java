package com.kimbap.service.order;

import com.kimbap.domain.cart.Cart;
import com.kimbap.domain.cart.CartItem;
import com.kimbap.domain.cart.MemoryCartItemRepository;
import com.kimbap.domain.cart.MemoryCartRepository;
import com.kimbap.domain.inventory.Inventory;
import com.kimbap.domain.inventory.InventoryId;
import com.kimbap.domain.inventory.MemoryInventoryRepository;
import com.kimbap.domain.order.MemoryOrderItemRepository;
import com.kimbap.domain.order.MemoryOrderRepository;
import com.kimbap.domain.order.MemoryPaymentRepository;
import com.kimbap.domain.product.MemoryProductRepository;
import com.kimbap.domain.product.Product;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderServiceImplTest {

    @Test
    void createOrderDecreasesInventoryAndSavesPayment() {
        MemoryCartRepository cartRepository = new MemoryCartRepository();
        MemoryCartItemRepository cartItemRepository = new MemoryCartItemRepository();
        MemoryProductRepository productRepository = new MemoryProductRepository();
        MemoryInventoryRepository inventoryRepository = new MemoryInventoryRepository();
        MemoryOrderRepository orderRepository = new MemoryOrderRepository();
        MemoryOrderItemRepository orderItemRepository = new MemoryOrderItemRepository();
        MemoryPaymentRepository paymentRepository = new MemoryPaymentRepository();

        cartRepository.save(new Cart(101L, 101L, 1L));
        cartItemRepository.save(new CartItem(1L, 101L, 2001L, 2));
        productRepository.save(new Product(2001L, "테스트 김밥", 1500, "", 1L));
        inventoryRepository.save(new Inventory(new InventoryId(1L, 2001L), 5));

        OrderServiceImpl orderService = new OrderServiceImpl(
                cartRepository, cartItemRepository, productRepository, inventoryRepository,
                orderRepository, orderItemRepository, paymentRepository, null
        );

        var order = orderService.createOrder(101L, "KAKAOPAY");

        assertEquals(3, inventoryRepository.findById(new InventoryId(1L, 2001L)).orElseThrow().getStockCount());
        assertEquals("APPROVED", paymentRepository.findByOrderId(order.getId()).orElseThrow().getStatus());
    }

    @Test
    void createOrderFailsWhenInventoryIsNotEnough() {
        MemoryCartRepository cartRepository = new MemoryCartRepository();
        MemoryCartItemRepository cartItemRepository = new MemoryCartItemRepository();
        MemoryProductRepository productRepository = new MemoryProductRepository();
        MemoryInventoryRepository inventoryRepository = new MemoryInventoryRepository();

        cartRepository.save(new Cart(202L, 202L, 2L));
        cartItemRepository.save(new CartItem(2L, 202L, 2002L, 4));
        productRepository.save(new Product(2002L, "부족 상품", 1000, "", 1L));
        inventoryRepository.save(new Inventory(new InventoryId(2L, 2002L), 1));

        OrderServiceImpl orderService = new OrderServiceImpl(
                cartRepository, cartItemRepository, productRepository, inventoryRepository,
                new MemoryOrderRepository(), new MemoryOrderItemRepository(), new MemoryPaymentRepository(), null
        );

        assertThrows(IllegalStateException.class, () -> orderService.createOrder(202L, "CARD"));
    }
}
