package com.kimbap.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.kimbap.service.store.StoreService;
import com.kimbap.service.cart.CartService;
import com.kimbap.service.order.OrderService;
import com.kimbap.domain.cart.Cart;
import com.kimbap.domain.cart.CartItem;
import com.kimbap.domain.inventory.InventoryId;
import com.kimbap.domain.inventory.InventoryRepository;
import com.kimbap.domain.order.OrderItem;
import com.kimbap.domain.order.OrderItemRepository;
import com.kimbap.domain.product.ProductRepository;
import com.kimbap.domain.store.Store;
import com.kimbap.domain.store.StoreRepository;
import com.kimbap.domain.order.Order;
import com.kimbap.domain.user.UserRepository;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class WebApiController implements HttpHandler {

    private final StoreService storeService;
    private final CartService cartService;
    private final OrderService orderService;
    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;
    private final OrderItemRepository orderItemRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;
    private final JsonResponseWriter responseWriter = new JsonResponseWriter();

    public WebApiController(StoreService storeService, CartService cartService, OrderService orderService) {
        this(storeService, cartService, orderService, null, null, null, null, null);
    }

    public WebApiController(StoreService storeService, CartService cartService, OrderService orderService,
                            ProductRepository productRepository, StoreRepository storeRepository,
                            OrderItemRepository orderItemRepository, InventoryRepository inventoryRepository,
                            UserRepository userRepository) {
        this.storeService = storeService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.productRepository = productRepository;
        this.storeRepository = storeRepository;
        this.orderItemRepository = orderItemRepository;
        this.inventoryRepository = inventoryRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // CORS 설정 완비
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        URI requestURI = exchange.getRequestURI();
        String path = requestURI.getPath();
        String query = requestURI.getQuery();
        String method = exchange.getRequestMethod();

        try {
            if ("/api/login".equals(path) && "POST".equalsIgnoreCase(method)) {
                HttpRequestParams params = HttpRequestParams.fromFormBody(exchange);
                String loginId = params.get("loginId");
                String password = params.get("password");
                var user = userRepository.findByLoginId(loginId == null ? "" : loginId).orElse(null);
                if (user == null || !user.getPassword().equals(password)) {
                    sendJsonResponse(exchange, 200, "{\"status\":\"FAIL\", \"message\":\"아이디 또는 비밀번호가 올바르지 않습니다.\"}");
                    return;
                }
                String response = String.format(
                        "{\"status\":\"SUCCESS\", \"userId\":%d, \"name\":\"%s\"}",
                        user.getId(),
                        escapeJson(user.getName())
                );
                sendJsonResponse(exchange, 200, response);
                return;
            }

            // 🏪 1. 주변 매장 검색 API (GET /api/stores)
            if ("/api/stores".equals(path) && "GET".equalsIgnoreCase(method)) {
                HttpRequestParams params = HttpRequestParams.fromQuery(query);
                double lat = params.getDoubleOrDefault("lat", 36.1460);
                double lon = params.getDoubleOrDefault("lon", 128.3925);
                Long productId = params.getLong("productId");
                if (productId == null) productId = params.getLong("prodId");

                // productId가 있으면 해당 상품 보유 매장, 없으면 주변 전체 편의점 검색
                List<Store> stores = storeService.searchNearbyStores(productId, lat, lon);

                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < stores.size(); i++) {
                    Store s = stores.get(i);
                    json.append(String.format("{\"id\":%d, \"name\":\"%s\", \"lat\":%f, \"lon\":%f}",
                            s.getId(), s.getName(), s.getLatitude(), s.getLongitude()));
                    if (i < stores.size() - 1) json.append(",");
                }
                json.append("]");

                sendJsonResponse(exchange, 200, json.toString());
                return;
            }

            else if ("/api/stores/products".equals(path) && "GET".equalsIgnoreCase(method)) {
                ensureReadRepositories();
                Long storeId = HttpRequestParams.fromQuery(query).getLong("storeId");
                if (storeId == null) {
                    sendJsonResponse(exchange, 400, "{\"status\":\"FAIL\", \"message\":\"storeId 파라미터가 필요합니다.\"}");
                    return;
                }

                var inventories = inventoryRepository.findByStoreId(storeId);
                var productsById = productRepository.findAll().stream()
                        .collect(Collectors.toMap(product -> product.getId(), Function.identity()));

                StringBuilder json = new StringBuilder("[");
                int written = 0;
                for (var inventory : inventories) {
                    var product = productsById.get(inventory.getId().getProductId());
                    if (product == null) continue;

                    if (written > 0) json.append(",");
                    json.append("{")
                            .append("\"productId\":").append(product.getId()).append(",")
                            .append("\"name\":\"").append(escapeJson(product.getName())).append("\",")
                            .append("\"price\":").append(product.getPrice()).append(",")
                            .append("\"imageUrl\":\"").append(escapeJson(product.getImageUrl())).append("\",")
                            .append("\"categoryId\":").append(product.getCategoryId()).append(",")
                            .append("\"stockCount\":").append(inventory.getStockCount())
                            .append("}");
                    written++;
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());
                return;
            }

            else if ("/api/stores/inventory".equals(path) && "GET".equalsIgnoreCase(method)) {
                Long storeId = HttpRequestParams.fromQuery(query).getLong("storeId");
                if (storeId == null) {
                    sendJsonResponse(exchange, 400, "{\"status\":\"FAIL\", \"message\":\"storeId 파라미터가 필요합니다.\"}");
                    return;
                }

                StringBuilder json = new StringBuilder("[");
                var inventories = inventoryRepository.findByStoreId(storeId);
                for (int i = 0; i < inventories.size(); i++) {
                    var inventory = inventories.get(i);
                    json.append("{")
                            .append("\"productId\":").append(inventory.getId().getProductId()).append(",")
                            .append("\"stockCount\":").append(inventory.getStockCount())
                            .append("}");
                    if (i < inventories.size() - 1) json.append(",");
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());
                return;
            }

            else if ("/api/cart".equals(path) && "GET".equalsIgnoreCase(method)) {
                ensureReadRepositories();
                Long userId = HttpRequestParams.fromQuery(query).getLong("userId");
                if (userId == null) userId = 1L;

                StringBuilder json = new StringBuilder();
                json.append("{\"status\":\"SUCCESS\",");
                Cart cart = cartService.getCart(userId).orElse(null);
                if (cart == null) {
                    json.append("\"cart\":null,\"items\":[]}");
                    sendJsonResponse(exchange, 200, json.toString());
                    return;
                }

                String storeName = storeRepository.findById(cart.getStoreId())
                        .map(Store::getName)
                        .orElse("");
                json.append("\"cart\":{")
                        .append("\"id\":").append(cart.getId()).append(",")
                        .append("\"userId\":").append(cart.getUserId()).append(",")
                        .append("\"storeId\":").append(cart.getStoreId()).append(",")
                        .append("\"storeName\":\"").append(escapeJson(storeName)).append("\"},")
                        .append("\"items\":[");

                List<CartItem> cartItems = cartService.getCartItems(userId);
                for (int i = 0; i < cartItems.size(); i++) {
                    CartItem item = cartItems.get(i);
                    var product = productRepository.findById(item.getProductId()).orElse(null);
                    if (product == null) continue;
                    json.append("{")
                            .append("\"productId\":").append(product.getId()).append(",")
                            .append("\"name\":\"").append(escapeJson(product.getName())).append("\",")
                            .append("\"price\":").append(product.getPrice()).append(",")
                            .append("\"imageUrl\":\"").append(escapeJson(product.getImageUrl())).append("\",")
                            .append("\"categoryId\":").append(product.getCategoryId()).append(",")
                            .append("\"quantity\":").append(item.getQuantity())
                            .append("}");
                    if (i < cartItems.size() - 1) json.append(",");
                }
                json.append("]}");
                sendJsonResponse(exchange, 200, json.toString());
                return;
            }

            else if ("/api/cart/items".equals(path) && "POST".equalsIgnoreCase(method)) {
                HttpRequestParams params = HttpRequestParams.fromFormBody(exchange);
                Long userId = params.getLong("userId");
                if (userId == null) userId = 1L;
                Long storeId = params.getLong("storeId");
                Long productId = params.getLong("productId");
                int quantity = params.getIntOrDefault("quantity", 0);

                if (storeId == null || productId == null) {
                    throw new IllegalArgumentException("필수 장바구니 정보(storeId, productId)가 누락되었습니다.");
                }
                if (quantity > 0) {
                    int stockCount = inventoryRepository.findById(new InventoryId(storeId, productId))
                            .map(inventory -> inventory.getStockCount())
                            .orElse(0);
                    if (stockCount < quantity) {
                        sendJsonResponse(exchange, 200, "{\"status\":\"FAIL\", \"message\":\"현재 재고가 부족하여 장바구니에 담을 수 없습니다.\"}");
                        return;
                    }
                }

                cartService.setProductQuantity(userId, storeId, productId, quantity);
                sendJsonResponse(exchange, 200, "{\"status\":\"SUCCESS\", \"message\":\"장바구니가 저장되었습니다.\"}");
                return;
            }

            else if ("/api/cart/clear".equals(path) && "POST".equalsIgnoreCase(method)) {
                HttpRequestParams params = HttpRequestParams.fromFormBody(exchange);
                Long userId = params.getLong("userId");
                if (userId == null) userId = 1L;

                cartService.clearCart(userId);
                sendJsonResponse(exchange, 200, "{\"status\":\"SUCCESS\", \"message\":\"장바구니가 비워졌습니다.\"}");
                return;
            }

            else if ("/api/orders".equals(path) && "GET".equalsIgnoreCase(method)) {
                ensureReadRepositories();
                Long userId = HttpRequestParams.fromQuery(query).getLong("userId");
                if (userId == null) userId = 1L;

                List<Order> orders = orderService.getOrdersByUserId(userId);
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < orders.size(); i++) {
                    Order order = orders.get(i);
                    String storeName = storeRepository.findById(order.getStoreId())
                            .map(Store::getName)
                            .orElse("");
                    json.append("{")
                            .append("\"id\":").append(order.getId()).append(",")
                            .append("\"userId\":").append(order.getUserId()).append(",")
                            .append("\"storeId\":").append(order.getStoreId()).append(",")
                            .append("\"storeName\":\"").append(escapeJson(storeName)).append("\",")
                            .append("\"createdAt\":\"").append(order.getCreatedAt()).append("\",")
                            .append("\"pickupBarcode\":\"").append(escapeJson(order.getPickupBarcode())).append("\",")
                            .append("\"status\":\"").append(escapeJson(order.getStatus())).append("\",")
                            .append("\"items\":[");

                    List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());
                    for (int j = 0; j < orderItems.size(); j++) {
                        OrderItem item = orderItems.get(j);
                        String productName = productRepository.findById(item.getProductId())
                                .map(product -> product.getName())
                                .orElse("");
                        json.append("{")
                                .append("\"productId\":").append(item.getProductId()).append(",")
                                .append("\"name\":\"").append(escapeJson(productName)).append("\",")
                                .append("\"quantity\":").append(item.getQuantity()).append(",")
                                .append("\"orderedPrice\":").append(item.getOrderedPrice())
                                .append("}");
                        if (j < orderItems.size() - 1) json.append(",");
                    }
                    json.append("]}");
                    if (i < orders.size() - 1) json.append(",");
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());
                return;
            }

            // 💳 2. 진짜 주문 생성 API (POST /api/orders)
            else if ("/api/orders".equals(path) && "POST".equalsIgnoreCase(method)) {
                HttpRequestParams params = HttpRequestParams.fromFormBody(exchange);
                Long userId = params.getLong("userId");
                if (userId == null) userId = 1L;
                String paymentMethod = params.getOrDefault("pay-method", "KAKAOPAY");
                Long storeId = params.getLong("storeId");
                Long productId = params.getLong("productId");
                int quantity = params.getIntOrDefault("quantity", 1);
                int price = params.getIntOrDefault("price", 0);
                String itemsParam = params.get("items");

                if (storeId == null) {
                    throw new IllegalArgumentException("필수 주문 정보(storeId)가 누락되었습니다.");
                }

                if (itemsParam != null && !itemsParam.isBlank()) {
                    cartService.clearCart(userId);
                    String[] itemTokens = itemsParam.split(",");
                    for (String itemToken : itemTokens) {
                        String[] parts = itemToken.split(":");
                        if (parts.length != 2) continue;

                        Long itemProductId = Long.parseLong(parts[0].trim());
                        int itemQuantity = Integer.parseInt(parts[1].trim());
                        if (itemQuantity <= 0) continue;

                        cartService.addProductToCart(userId, storeId, itemProductId, itemQuantity);
                        System.out.println(String.format("✨ [실시간 연동] 매장:%d, 상품:%d, 수량:%d개 장바구니 적재!", storeId, itemProductId, itemQuantity));
                    }
                } else if (productId != null) {
                    cartService.addProductToCart(userId, storeId, productId, quantity);
                    System.out.println(String.format("✨ [실시간 연동] 매장:%d, 상품:%d, 가격:%d원 장바구니 적재!", storeId, productId, price));
                } else {
                    throw new IllegalArgumentException("필수 주문 정보(productId 또는 items)가 누락되었습니다.");
                }

                // 서비스 레이어를 통한 진짜 주문 및 바코드 생성
                Order finalOrder = orderService.createOrder(userId, paymentMethod);

                // 🚨 [교정]: 컨트롤러 내부에 존재하던 스레드 타이머 중복 로직 영구 삭제!
                // (이 책임은 이제 Main에서 가동한 NoShowOrderScheduler가 전담 관리합니다)

                String response = String.format(
                        "{\"status\":\"SUCCESS\", \"message\":\"결제가 정상 완료되었습니다.\", \"orderId\":%d, \"barcode\":\"%s\"}",
                        finalOrder.getId(),
                        finalOrder.getPickupBarcode()
                );

                sendJsonResponse(exchange, 200, response);
                return;
            }

            // 🔎 3. 🆕 [신규] 실시간 주문 상세 상태 조회 API (GET /api/orders/status)
            // 프론트엔드가 이 통로를 호출하여 실시간 취소 여부 및 알림창 정보를 동적으로 긁어갑니다.
            else if ("/api/orders/status".equals(path) && "GET".equalsIgnoreCase(method)) {
                Long orderId = HttpRequestParams.fromQuery(query).getLong("orderId");

                if (orderId == null) {
                    sendJsonResponse(exchange, 400, "{\"status\":\"FAIL\", \"message\":\"orderId 파라미터가 필요합니다.\"}");
                    return;
                }

                // 🌟 가상 데모 문자열 싹 걷어내고, 서비스 계층을 통해 진짜 도메인 상태 획득
                // (orderService 인터페이스에 getOrderById를 추가해 아래처럼 연결하는 것이 정석입니다)
                try {
                    Order order = orderService.getOrderById(orderId);

                    // 정환님이 요청한 프론트엔드 맞춤 알림 데이터 바인딩 ("몇시, 어디서, 무엇을")
                    // 필요에 따라 서비스 단에서 매장명 및 상품명을 가공해 넘기도록 도메인 구조와 결합하세요.
                    String jsonResponse = String.format(
                            "{\"orderId\":%d, \"status\":\"%s\", \"orderTime\":\"%s\"}",
                            order.getId(),
                            order.getStatus(),
                            order.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                    );
                    sendJsonResponse(exchange, 200, jsonResponse);
                } catch (Exception e) {
                    sendJsonResponse(exchange, 404, "{\"status\":\"NOT_FOUND\", \"message\":\"존재하지 않는 주문입니다.\"}");
                }
                return;
            }

            else if ("/api/orders/pickup".equals(path) && "POST".equalsIgnoreCase(method)) {
                Long orderId = HttpRequestParams.fromQuery(query).getLong("orderId");

                if (orderId == null) {
                    sendJsonResponse(exchange, 400, "{\"status\":\"FAIL\", \"message\":\"orderId 파라미터가 필요합니다.\"}");
                    return;
                }

                try {
                    orderService.pickupOrder(orderId);
                    sendJsonResponse(exchange, 200, "{\"status\":\"SUCCESS\", \"message\":\"수령 완료 처리되었습니다.\"}");
                } catch (IllegalStateException e) {
                    sendJsonResponse(exchange, 200, String.format("{\"status\":\"FAIL\", \"message\":\"%s\"}", e.getMessage()));
                }
                return;
            }

            // 매칭되는 API 경로가 없을 때 방어선
            exchange.sendResponseHeaders(404, -1);

        } catch (Exception e) {
            System.err.println("🚨 [WebApiController 런타임 에러 발생]: " + e.getMessage());
            e.printStackTrace();

            String errorResponse = String.format("{\"status\":\"FAIL\", \"message\":\"요청 실패 원인: %s\"}", e.getMessage());
            sendJsonResponse(exchange, 200, errorResponse); // 프론트엔드 예외 처리를 유도하기 위해 안전하게 송신
        }
    }

    // 💡 공통 응답 전송용 프라이빗 유틸리티 메서드 (중복 제거 및 가독성 확보)
    private void sendJsonResponse(HttpExchange exchange, int statusCode, String jsonMessage) throws IOException {
        responseWriter.send(exchange, statusCode, jsonMessage);
    }

    private void ensureReadRepositories() {
        if (productRepository == null || storeRepository == null || orderItemRepository == null) {
            throw new IllegalStateException("조회용 Repository가 WebApiController에 주입되지 않았습니다.");
        }
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}
