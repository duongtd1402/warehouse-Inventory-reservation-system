package com.example.warehouse.reservation.domain.state;

import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationStatus;

public class ConfirmedState implements ReservationState {
    public static final ConfirmedState INSTANCE = new ConfirmedState();

    private ConfirmedState() {}

    @Override
    public void confirm(Reservation reservation) {
        throw new IllegalStateException("Reservation is already confirmed.");
    }

    @Override
    public void cancel(Reservation reservation) {
        throw new IllegalStateException("Cannot cancel an already confirmed reservation.");
    }

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.CONFIRMED;
    }
}
