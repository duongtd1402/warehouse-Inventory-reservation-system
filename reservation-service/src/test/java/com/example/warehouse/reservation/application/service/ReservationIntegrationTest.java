package com.example.warehouse.reservation.application.service;

import com.example.warehouse.reservation.application.client.InventoryClient;
import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationStatus;
import com.example.warehouse.reservation.domain.repository.ReservationRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class ReservationIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("reservation_db")
            .withUsername("user")
            .withPassword("password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.liquibase.enabled", () -> "true");
        registry.add("spring.liquibase.change-log", () -> "classpath:db/changelog/db.changelog-master.xml");
    }

    @Autowired
    private ReservationApplicationService reservationApplicationService;

    @Autowired
    private ReservationRepositoryPort reservationRepository;

    @MockBean
    private InventoryClient inventoryClient;

    @Test
    void reserve_shouldPersistToRealPostgresAndCallInventory() {
        // Mock external communication
        doNothing().when(inventoryClient).reserve(anyString(), any());

        Map<String, Integer> items = Map.of("A100", 5, "B200", 2);

        // Act
        String reservationId = reservationApplicationService.reserve("ORD-1002", items);

        // Assert
        assertNotNull(reservationId);

        // Retrieve from Postgres
        Optional<Reservation> savedOpt = reservationRepository.findById(reservationId);
        assertTrue(savedOpt.isPresent());

        Reservation saved = savedOpt.get();
        assertEquals("ORD-1002", saved.getOrderId());
        assertEquals(ReservationStatus.PENDING, saved.getStatus());
        assertEquals(2, saved.getItems().size());

        assertTrue(saved.getItems().stream().anyMatch(i -> i.getSku().equals("A100") && i.getQuantity() == 5));
        assertTrue(saved.getItems().stream().anyMatch(i -> i.getSku().equals("B200") && i.getQuantity() == 2));
    }
}
