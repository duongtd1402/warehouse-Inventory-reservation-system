package com.example.warehouse.inventory.application.service;

import com.example.warehouse.inventory.application.dto.InventoryItemRequest;
import com.example.warehouse.inventory.application.exception.InsufficientStockException;
import com.example.warehouse.inventory.domain.model.Inventory;
import com.example.warehouse.inventory.domain.repository.InventoryRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class InventoryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("inventory_db")
            .withUsername("user")
            .withPassword("password");

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
        registry.add("spring.liquibase.enabled", () -> "true");
        registry.add("spring.liquibase.change-log", () -> "classpath:db/changelog/db.changelog-master.xml");
    }

    @Autowired
    private InventoryApplicationService inventoryApplicationService;

    @Autowired
    private InventoryRepositoryPort inventoryRepository;

    @BeforeEach
    void setUp() {
        // Initialize SKU A100 with total=10, available=10, reserved=0
        Inventory inventory = new Inventory("A100", 10, 10, 0, 0L);
        inventoryRepository.save(inventory);
    }

    @Test
    void reserve_withTenConcurrentRequestsExceedingStock_shouldHaveExactlyFiveSuccessAndFiveFailures() throws InterruptedException {
        int numberOfThreads = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(numberOfThreads);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 0; i < numberOfThreads; i++) {
            final int id = i;
            executorService.submit(() -> {
                try {
                    startLatch.await(); // Synchronize thread start
                    List<InventoryItemRequest> items = List.of(new InventoryItemRequest("A100", 2));
                    inventoryApplicationService.reserve("RES-" + id, items);
                    successCount.incrementAndGet();
                } catch (InsufficientStockException e) {
                    failureCount.incrementAndGet();
                } catch (Exception e) {
                    System.err.println("Unexpected exception in integration test thread: " + e.getMessage());
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Fire all threads simultaneously
        startLatch.countDown();
        doneLatch.await(); // Wait for completion

        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);

        // Verification: Exactly 5 threads succeeded (reserving 2 items each) and 5 failed
        assertEquals(5, successCount.get(), "Exactly 5 reservations should succeed");
        assertEquals(5, failureCount.get(), "Exactly 5 reservations should fail");

        // Verify DB State in the real PostgreSQL container
        Inventory finalInventory = inventoryRepository.findBySku("A100")
                .orElseThrow(() -> new AssertionError("A100 inventory not found"));
        
        assertEquals(10, finalInventory.getTotalStock(), "Total stock should remain 10");
        assertEquals(0, finalInventory.getAvailableStock(), "Available stock should be exactly 0 (10 - 5*2)");
        assertEquals(10, finalInventory.getReservedStock(), "Reserved stock should be exactly 10");
    }
}
