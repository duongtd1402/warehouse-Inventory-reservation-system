package com.example.warehouse.reservation.domain.state;

import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationStatus;

public class CancelledState implements ReservationState {
    public static final CancelledState INSTANCE = new CancelledState();

    private CancelledState() {}

    @Override
    public void confirm(Reservation reservation) {
        throw new IllegalStateException("Cannot confirm a cancelled reservation.");
    }

    @Override
    public void cancel(Reservation reservation) {
        throw new IllegalStateException("Reservation is already cancelled.");
    }

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.CANCELLED;
    }
}
