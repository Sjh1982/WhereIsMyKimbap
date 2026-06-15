package com.kimbap.service.order;

import com.kimbap.domain.cart.CartItem;
import com.kimbap.domain.cart.CartItemRepository;
import com.kimbap.domain.cart.CartRepository;
import com.kimbap.domain.inventory.InventoryId;
import com.kimbap.domain.inventory.InventoryRepository;
import com.kimbap.domain.order.*;
import com.kimbap.domain.product.ProductRepository;
import com.kimbap.infrastructure.database.DatabaseConnectionManager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class OrderServiceImpl implements OrderService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final DatabaseConnectionManager connectionManager;

    private long orderSequence = 1L;
    private long orderItemSequence = 1L;
    private long paymentSequence = 1L;

    public OrderServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository,
                            ProductRepository productRepository, InventoryRepository inventoryRepository,
                            OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this(cartRepository, cartItemRepository, productRepository, inventoryRepository, orderRepository, orderItemRepository,
                new MemoryPaymentRepository(), null);
    }

    public OrderServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository,
                            ProductRepository productRepository, InventoryRepository inventoryRepository,
                            OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                            DatabaseConnectionManager connectionManager) {
        this(cartRepository, cartItemRepository, productRepository, inventoryRepository, orderRepository, orderItemRepository,
                new MemoryPaymentRepository(), connectionManager);
    }

    public OrderServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository,
                            ProductRepository productRepository, InventoryRepository inventoryRepository,
                            OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                            PaymentRepository paymentRepository, DatabaseConnectionManager connectionManager) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
        this.connectionManager = connectionManager;
        this.orderSequence = orderRepository.findAll().stream()
                .mapToLong(Order::getId)
                .max()
                .orElse(0L) + 1L;
        this.orderItemSequence = orderItemRepository.nextId();
        this.paymentSequence = paymentRepository.nextId();
    }

    @Override
    public Order createOrder(Long userId, String paymentMethod) {
        boolean transactional = connectionManager != null && !connectionManager.isTransactionActive();
        if (transactional) {
            connectionManager.beginTransaction();
        }
        try {
            Order order = createOrderInternal(userId, paymentMethod);
            if (transactional) {
                connectionManager.commitTransaction();
            }
            return order;
        } catch (RuntimeException e) {
            if (transactional) {
                connectionManager.rollbackTransaction();
            }
            throw e;
        }
    }

    private Order createOrderInternal(Long userId, String paymentMethod) {
        // 1. 유저의 장바구니 마스터와 상세 아이템들을 긁어옵니다.
        var cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니가 비어있어 주문을 생성할 수 없습니다."));
        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("장바구니가 비어있어 주문을 생성할 수 없습니다.");
        }

        for (CartItem cartItem : cartItems) {
            var product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new IllegalStateException("상품 정보가 존재하지 않습니다. productId=" + cartItem.getProductId()));
            var inventory = inventoryRepository.findById(new InventoryId(cart.getStoreId(), cartItem.getProductId()))
                    .orElseThrow(() -> new IllegalStateException("재고 정보가 존재하지 않습니다. 상품명: " + product.getName()));
            if (inventory.getStockCount() < cartItem.getQuantity()) {
                throw new IllegalStateException(String.format(
                        "재고 부족: %s 현재 재고는 %d개이며 요청 수량은 %d개입니다.",
                        product.getName(), inventory.getStockCount(), cartItem.getQuantity()
                ));
            }
        }

        // 2. 가상 영수증 바코드(UUID 앞 8자리)를 생성하여 주문 마스터 객체 생성
        String barcode = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Order order = new Order(orderSequence++, userId, cart.getStoreId(), barcode);
        orderRepository.save(order);

        int totalAmount = 0;

        // 3. 장바구니 품목들을 하나씩 주문 상세(OrderItem)로 이식하면서 재고 차감 및 시점 단가 스냅샷 적재
        for (CartItem cartItem : cartItems) {
            var product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new IllegalStateException("상품 정보가 존재하지 않습니다."));

            // [핵심 설계 반영]: 주문 시점의 상품 단가를 그대로 스냅샷(orderedPrice)으로 저장
            int orderedPrice = product.getPrice();
            totalAmount += orderedPrice * cartItem.getQuantity();

            OrderItem orderItem = new OrderItem(
                    orderItemSequence++, order.getId(), cartItem.getProductId(), cartItem.getQuantity(), orderedPrice
            );
            orderItemRepository.save(orderItem);

            // [재고 차감]: 해당 매장의 해당 상품 실시간 가상 DB 재고를 수량만큼 마이너스(-) 처리
            InventoryId invId = new InventoryId(cart.getStoreId(), cartItem.getProductId());
            inventoryRepository.findById(invId).ifPresent(inv -> {
                inv.changeStock(-cartItem.getQuantity());
                inventoryRepository.save(inv);
            });
        }

        // 4. 결제(Payment) 마스터 영수증 발행 및 저장
        Payment payment = new Payment(paymentSequence++, order.getId(), totalAmount, paymentMethod);
        paymentRepository.save(payment);
        System.out.println("💳 [결제 시스템] 총 " + totalAmount + "원 결제 승인 완료 (" + paymentMethod + ")");

        // 5. 주문 프로세스가 성공했으므로 유저의 장바구니를 깨끗하게 비워줍니다.
        cartItemRepository.deleteByCartId(cart.getId());
        cartRepository.deleteById(cart.getId());

        return order;
    }

    @Override
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 주문입니다."));
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                .collect(Collectors.toList());
    }

    @Override
    public void pickupOrder(Long orderId) {
        Order order = getOrderById(orderId);
        if ("CANCELED".equals(order.getStatus())) {
            throw new IllegalStateException("이미 자동 취소된 주문입니다.");
        }

        boolean isExpired = Duration.between(order.getCreatedAt(), LocalDateTime.now()).toMinutes() >= 1;
        if (isExpired && "PENDING".equals(order.getStatus())) {
            cancelNoShowOrder(orderId);
            throw new IllegalStateException("1분이 지나 자동 취소된 주문입니다.");
        }

        order.changeStatus("PICKED_UP");
        orderRepository.save(order);
    }

    @Override
    public void cancelNoShowOrder(Long orderId) {
        // 1. 저장소에서 주문을 단 한 번만 명확하게 조회합니다.
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 주문입니다."));

        // 2. 방어선: PENDING(대기중) 상태일 때만 취소 로직을 수행합니다.
        if (!"PENDING".equals(order.getStatus())) {
            return;
        }

        // 3. 주문 마스터 상태를 취소(CANCELED)로 변경합니다.
        order.changeStatus("CANCELED");
        orderRepository.save(order);
        paymentRepository.findByOrderId(orderId).ifPresent(payment -> {
            payment.refund();
            paymentRepository.save(payment);
        });

        int totalRefundPrice = 0;
        StringBuilder productDetails = new StringBuilder();

        // 4. 이 주문에 묶여있던 상세 아이템들을 전부 긁어옵니다.
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);

        for (OrderItem item : orderItems) {
            // [재고 원복]: 해당 매장의 해당 상품 실시간 DB 재고를 수량만큼 다시 플러스(+) 처리
            InventoryId invId = new InventoryId(order.getStoreId(), item.getProductId());
            inventoryRepository.findById(invId).ifPresent(inv -> {
                inv.changeStock(item.getQuantity());
                inventoryRepository.save(inv);
            });

            // [정석 환불가 연산]: 상품 마스터 가격이 아닌, orderedPrice(주문 당시 스냅샷 단가)를 활용하여 연산
            int price = item.getOrderedPrice(); // int 타입 필드여야 합니다.
            int quantity = item.getQuantity();
            totalRefundPrice += (price * quantity);

            // 알림창 및 콘솔에 띄울 상품명 요약 조립 (만약 상품명이 필요하면 마스터를 참조)
            productRepository.findById(item.getProductId()).ifPresent(prod -> {
                productDetails.append(String.format("[%s %d개] ", prod.getName(), quantity));
            });
        }

        // 5. 🖨️ 백엔드 콘솔에 환불 완료 오피셜 메시지 출력
        System.out.println("\n==================================================");
        System.out.println("🚨 [노쇼 시스템] 자동 취소 및 환불 처리가 완료되었습니다.");
        System.out.println("🆔 취소 주문 번호: " + orderId);
        System.out.println("📦 취소 상품 내역: " + productDetails.toString());
        System.out.println("💳 환불 처리 금액: 총 " + totalRefundPrice + "원이 가상 계좌로 반환되었습니다.");
        System.out.println("==================================================");
    }

    @Override
    public void checkAndCancelTimeoutOrders() {
        // 1. 저장소에서 전체 주문을 긁어옵니다.
        List<com.kimbap.domain.order.Order> allOrders = orderRepository.findAll();
        if (allOrders == null || allOrders.isEmpty()) return;

        // 2. 전체 주문 중 아직 찾아가지 않은 'PENDING' 상태의 주문을 전수조사합니다.
        for (com.kimbap.domain.order.Order order : allOrders) {
            boolean isExpired = Duration.between(order.getCreatedAt(), LocalDateTime.now()).toMinutes() >= 1;
            if ("PENDING".equals(order.getStatus()) && isExpired) {
                System.out.println("🔍 [상시 감시자] 미수령 방치 주문 발견! 주문 ID: " + order.getId());

                // 3. 기존에 정환님이 만들어 두신 취소 및 재고 원복 로직을 호출합니다.
                cancelNoShowOrder(order.getId());
            }
        }
    }
}
