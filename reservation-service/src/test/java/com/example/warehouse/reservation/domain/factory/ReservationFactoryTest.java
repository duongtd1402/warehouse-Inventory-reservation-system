package com.example.warehouse.reservation.domain.factory;

import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationStatus;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReservationFactoryTest {

    @Test
    void create_withValidInput_shouldSucceed() {
        Map<String, Integer> items = Map.of("A100", 5, "B200", 10);

        Reservation reservation = ReservationFactory.create("ORD-1001", items);

        assertNotNull(reservation.getId());
        assertEquals("ORD-1001", reservation.getOrderId());
        assertEquals(ReservationStatus.PENDING, reservation.getStatus());
        assertEquals(2, reservation.getItems().size());
        
        assertTrue(reservation.getItems().stream().anyMatch(i -> i.getSku().equals("A100") && i.getQuantity() == 5));
        assertTrue(reservation.getItems().stream().anyMatch(i -> i.getSku().equals("B200") && i.getQuantity() == 10));
    }

    @Test
    void create_withNullOrderId_shouldThrowException() {
        Map<String, Integer> items = Map.of("A100", 5);
        assertThrows(IllegalArgumentException.class, () -> ReservationFactory.create(null, items));
    }

    @Test
    void create_withEmptyOrderId_shouldThrowException() {
        Map<String, Integer> items = Map.of("A100", 5);
        assertThrows(IllegalArgumentException.class, () -> ReservationFactory.create("  ", items));
    }

    @Test
    void create_withNullItems_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> ReservationFactory.create("ORD-1001", null));
    }

    @Test
    void create_withEmptyItems_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> ReservationFactory.create("ORD-1001", Collections.emptyMap()));
    }

    @Test
    void create_withNegativeQuantity_shouldThrowException() {
        Map<String, Integer> items = Map.of("A100", -5);
        assertThrows(IllegalArgumentException.class, () -> ReservationFactory.create("ORD-1001", items));
    }
}
