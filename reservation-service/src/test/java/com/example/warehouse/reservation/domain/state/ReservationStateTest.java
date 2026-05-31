package com.example.warehouse.reservation.domain.state;

import com.example.warehouse.reservation.application.client.InventoryClient;
import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationItem;
import com.example.warehouse.reservation.domain.model.ReservationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationStateTest {

    private Reservation reservation;
    private InventoryClient inventoryClient;

    @BeforeEach
    void setUp() {
        reservation = new Reservation();
        reservation.setId("RES-123");
        reservation.setOrderId("ORD-123");
        reservation.setStatus(ReservationStatus.PENDING);
        
        ReservationItem item = new ReservationItem("A100", 5, reservation);
        reservation.setItems(List.of(item));

        inventoryClient = mock(InventoryClient.class);
    }

    @Test
    void pendingState_confirm_shouldTransitionsToConfirmed() {
        reservation.confirm(inventoryClient);

        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
        verify(inventoryClient, times(1)).confirm(reservation.getItems());
    }

    @Test
    void pendingState_cancel_shouldTransitionsToCancelled() {
        reservation.cancel(inventoryClient);

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(inventoryClient, times(1)).cancel(reservation.getItems());
    }

    @Test
    void confirmedState_confirm_shouldThrowException() {
        reservation.setStatus(ReservationStatus.CONFIRMED);

        assertThrows(IllegalStateException.class, () -> reservation.confirm(inventoryClient));
    }

    @Test
    void confirmedState_cancel_shouldThrowException() {
        reservation.setStatus(ReservationStatus.CONFIRMED);

        assertThrows(IllegalStateException.class, () -> reservation.cancel(inventoryClient));
    }

    @Test
    void cancelledState_confirm_shouldThrowException() {
        reservation.setStatus(ReservationStatus.CANCELLED);

        assertThrows(IllegalStateException.class, () -> reservation.confirm(inventoryClient));
    }

    @Test
    void cancelledState_cancel_shouldThrowException() {
        reservation.setStatus(ReservationStatus.CANCELLED);

        assertThrows(IllegalStateException.class, () -> reservation.cancel(inventoryClient));
    }
}
