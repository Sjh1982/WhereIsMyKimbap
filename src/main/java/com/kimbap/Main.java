package com.kimbap;

import com.kimbap.controller.WebApiController;
import com.kimbap.controller.StaticResourceHandler;
import com.kimbap.domain.cart.JdbcCartItemRepository;
import com.kimbap.domain.cart.JdbcCartRepository;
import com.kimbap.domain.category.Category;
import com.kimbap.domain.category.JdbcCategoryRepository;
import com.kimbap.domain.inventory.JdbcInventoryRepository;
import com.kimbap.domain.order.JdbcOrderItemRepository;
import com.kimbap.domain.order.JdbcOrderRepository;
import com.kimbap.domain.order.JdbcPaymentRepository;
import com.kimbap.domain.product.JdbcProductRepository;
import com.kimbap.domain.store.JdbcStoreRepository;
import com.kimbap.domain.user.JdbcUserRepository;
import com.kimbap.infrastructure.config.AppConfig;
import com.kimbap.infrastructure.database.DatabaseConnectionManager;
import com.kimbap.infrastructure.database.DatabaseInitializer;
import com.kimbap.infrastructure.database.ProductDataSeeder;
import com.kimbap.infrastructure.database.StoreCsvLoader;
import com.kimbap.infrastructure.database.UserDataSeeder;
import com.kimbap.infrastructure.schedular.NoShowOrderScheduler;
import com.kimbap.service.cart.CartServiceImpl;
import com.kimbap.service.order.OrderServiceImpl;
import com.kimbap.service.store.StoreServiceImpl;
import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("==================================================");
        System.out.println("   🏪 픽업 편의점 시스템 가동 엔트리포인트 (OOP)   ");
        System.out.println("==================================================");
        AppConfig appConfig = new AppConfig();

        // 1. MySQL 데이터베이스 인프라 레이어 초기화
        DatabaseConnectionManager connectionManager = new DatabaseConnectionManager();
        DatabaseInitializer databaseInitializer = new DatabaseInitializer(connectionManager);
        databaseInitializer.initialize();

        JdbcStoreRepository storeRepository = new JdbcStoreRepository(connectionManager);
        JdbcCategoryRepository categoryRepository = new JdbcCategoryRepository(connectionManager);
        JdbcProductRepository productRepository = new JdbcProductRepository(connectionManager);
        JdbcInventoryRepository inventoryRepository = new JdbcInventoryRepository(connectionManager);
        JdbcOrderRepository orderRepository = new JdbcOrderRepository(connectionManager);
        JdbcOrderItemRepository orderItemRepository = new JdbcOrderItemRepository(connectionManager);
        JdbcPaymentRepository paymentRepository = new JdbcPaymentRepository(connectionManager);
        JdbcCartRepository cartRepository = new JdbcCartRepository(connectionManager);
        JdbcCartItemRepository cartItemRepository = new JdbcCartItemRepository(connectionManager);
        JdbcUserRepository userRepository = new JdbcUserRepository(connectionManager);

        // 2. 외부 CSV 매장 기초 인프라 로드 (총 479개 점포)
        StoreCsvLoader csvLoader = new StoreCsvLoader(storeRepository);
        csvLoader.loadStoreDate("src/main/resources/stores.csv");

        // 3. 기본 마스터 카테고리 설정
        Category generalCategory = new Category(1L, "종합 편의점 물품");
        categoryRepository.save(generalCategory);

        // 4. [책임 격리] 전용 Seeder 클래스 위임을 통한 200종 상품 및 100종 분산 재고 적재
        ProductDataSeeder dataSeeder = new ProductDataSeeder(productRepository, inventoryRepository, storeRepository);
        dataSeeder.seedLargeScaleInventory();
        new UserDataSeeder(userRepository).seedDefaultUser();

        // 5. 비즈니스 서비스 레이어 DI 조립
        StoreServiceImpl storeService = new StoreServiceImpl(storeRepository, inventoryRepository);
        CartServiceImpl cartService = new CartServiceImpl(cartRepository, cartItemRepository);
        OrderServiceImpl orderService = new OrderServiceImpl(
                cartRepository, cartItemRepository, productRepository, inventoryRepository,
                orderRepository, orderItemRepository, paymentRepository, connectionManager
        );

        // 6. 내장 웹 서버 가동 및 비즈니스 컨트롤러 바인딩
        HttpServer server = HttpServer.create(new InetSocketAddress(appConfig.serverPort()), 0);
        server.createContext("/api", new WebApiController(
                storeService, cartService, orderService,
                productRepository, storeRepository, orderItemRepository, inventoryRepository, userRepository
        ));
        server.createContext("/", new StaticResourceHandler(appConfig.staticVersion()));
        server.setExecutor(null);
        server.start();

        // 경로를 간결하게 바꾸고 인텔리제이의 도움을 받음
        NoShowOrderScheduler noShowScheduler = new NoShowOrderScheduler(orderService);
        noShowScheduler.start();

        System.out.println("\n==================================================");
        System.out.println("🚀 백엔드 코어 웹 인프라가 완전히 성공적으로 구동되었습니다.");
        System.out.println("🌐 대기 중인 프론트 연동 주소: http://localhost:" + appConfig.serverPort());
        System.out.println("==================================================");
    }
}
