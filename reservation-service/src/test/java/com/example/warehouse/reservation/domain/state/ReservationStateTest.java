package com.example.warehouse.reservation.domain.state;

import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationItem;
import com.example.warehouse.reservation.domain.model.ReservationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationStateTest {

    private Reservation reservation;

    @BeforeEach
    void setUp() {
        reservation = new Reservation();
        reservation.setId("RES-123");
        reservation.setOrderId("ORD-123");
        reservation.setStatus(ReservationStatus.PENDING);
        
        ReservationItem item = new ReservationItem("A100", 5, reservation);
        reservation.setItems(List.of(item));
    }

    @Test
    void pendingState_confirm_shouldTransitionsToConfirmed() {
        reservation.confirm();

        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
    }

    @Test
    void pendingState_cancel_shouldTransitionsToCancelled() {
        reservation.cancel();

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    void confirmedState_confirm_shouldThrowException() {
        reservation.setStatus(ReservationStatus.CONFIRMED);

        assertThrows(IllegalStateException.class, () -> reservation.confirm());
    }

    @Test
    void confirmedState_cancel_shouldThrowException() {
        reservation.setStatus(ReservationStatus.CONFIRMED);

        assertThrows(IllegalStateException.class, () -> reservation.cancel());
    }

    @Test
    void cancelledState_confirm_shouldThrowException() {
        reservation.setStatus(ReservationStatus.CANCELLED);

        assertThrows(IllegalStateException.class, () -> reservation.confirm());
    }

    @Test
    void cancelledState_cancel_shouldThrowException() {
        reservation.setStatus(ReservationStatus.CANCELLED);

        assertThrows(IllegalStateException.class, () -> reservation.cancel());
    }
}
